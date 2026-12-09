package com.kwabor.shared.presentation.auth

import com.kwabor.shared.domain.auth.AccountDeletionOutcome
import com.kwabor.shared.domain.auth.AccountDeletionRequest
import com.kwabor.shared.domain.auth.AccountSetupStatus
import com.kwabor.shared.domain.auth.AuthRepository
import com.kwabor.shared.domain.auth.AuthSession
import com.kwabor.shared.domain.auth.AuthSessionPurpose
import com.kwabor.shared.domain.auth.CompleteOnboardingRequest
import com.kwabor.shared.domain.auth.LegalDocumentRevision
import com.kwabor.shared.domain.auth.LegalDocumentType
import com.kwabor.shared.domain.auth.PromoterActivationContext
import com.kwabor.shared.domain.auth.PromoterActivationRequest
import com.kwabor.shared.domain.auth.PromoterActivationResult
import com.kwabor.shared.domain.auth.SocialAuthProvider
import com.kwabor.shared.domain.auth.SocialSignInRequest
import com.kwabor.shared.domain.core.DomainError
import com.kwabor.shared.domain.core.DomainResult
import com.kwabor.shared.domain.i18n.AppLocale
import com.kwabor.shared.i18n.stringsFor
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthPresenterTest {
    private val strings = stringsFor(AppLocale.French)

    @Test
    fun activeLegalDocumentUrlRequiresOneMatchForTheRequestedTypeAndLocale() = runTest {
        val terms = LegalDocumentRevision(
            id = "terms-fr",
            type = LegalDocumentType.Terms,
            version = "1",
            locale = AppLocale.French,
            url = "https://example.test/terms-fr",
            effectiveAtEpochMilliseconds = 0,
        )
        val privacy = terms.copy(id = "privacy-fr", type = LegalDocumentType.PrivacyPolicy)
        val duplicatePrivacy = privacy.copy(id = "other-privacy-fr")
        val englishTerms = terms.copy(id = "terms-en", locale = AppLocale.English)
        val presenter = AuthPresenter(
            FakeAuthRepository(legalDocuments = listOf(terms, privacy, duplicatePrivacy, englishTerms)),
        )

        assertEquals(terms.url, presenter.activeLegalDocumentUrl(LegalDocumentType.Terms, AppLocale.French))
        assertNull(presenter.activeLegalDocumentUrl(LegalDocumentType.PrivacyPolicy, AppLocale.French))
        assertNull(presenter.activeLegalDocumentUrl(LegalDocumentType.Terms, AppLocale.Spanish))
    }

    @Test
    fun loadCurrentSession_doesNotAuthenticateIncompleteAccount() = runTest {
        val presenter =
            AuthPresenter(FakeAuthRepository(currentSession = authSession(AccountSetupStatus.OnboardingRequired)))

        val state = presenter.loadCurrentSession(initialAuthUiState(), strings)

        assertTrue(state.hasSession)
        assertFalse(state.hasPasswordRecoverySession)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun loadCurrentSession_marksCompletedAccountAsAuthenticated() = runTest {
        val presenter = AuthPresenter(FakeAuthRepository(currentSession = authSession(AccountSetupStatus.Complete)))

        val state = presenter.loadCurrentSession(initialAuthUiState(), strings)

        assertTrue(state.isAuthenticated)
    }

    @Test
    fun loadCurrentSession_neverAuthenticatesPasswordRecoverySession() = runTest {
        val recoverySession = authSession(AccountSetupStatus.Complete).copy(
            purpose = AuthSessionPurpose.PasswordRecovery,
        )
        val presenter = AuthPresenter(FakeAuthRepository(currentSession = recoverySession))

        val state = presenter.loadCurrentSession(initialAuthUiState(), strings)

        assertTrue(state.hasSession)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun signInWithEmail_preservesIncompleteServerStatus() = runTest {
        val presenter = AuthPresenter(
            FakeAuthRepository(signInResult = DomainResult.Success(authSession(AccountSetupStatus.OnboardingRequired))),
        )

        val state = presenter.signInWithEmail(initialAuthUiState(), "user@kwabor.test", "password123", strings)

        assertTrue(state.hasSession)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun signInWithSocialIdToken_mapsPermissionErrorToSafeMessage() = runTest {
        val presenter = AuthPresenter(
            FakeAuthRepository(socialResult = DomainResult.Failure(DomainError.PermissionDenied("technical"))),
        )

        val state = presenter.signInWithSocialIdToken(
            state = initialAuthUiState(),
            request = SocialSignInRequest(
                provider = SocialAuthProvider.Google,
                idToken = "id-token",
                rawNonce = "raw-nonce",
            ),
            strings = strings,
        )

        assertEquals(strings.authPermissionDenied, state.errorMessage)
        assertFalse(state.isAuthenticated)
    }

    @Test
    fun signOut_clearsSession() = runTest {
        val presenter = AuthPresenter(FakeAuthRepository())

        val state = presenter.signOut(
            initialAuthUiState().copy(currentSession = authSession(AccountSetupStatus.Complete)),
            strings,
        )

        assertFalse(state.hasSession)
        assertEquals(strings.authSignedOut, state.noticeMessage)
    }
}

private class FakeAuthRepository(
    private val currentSession: AuthSession? = null,
    private val signInResult: DomainResult<AuthSession> = DomainResult.Success(
        authSession(AccountSetupStatus.Complete),
    ),
    private val socialResult: DomainResult<AuthSession> = DomainResult.Success(
        authSession(AccountSetupStatus.Complete),
    ),
    private val legalDocuments: List<LegalDocumentRevision> = emptyList(),
) : AuthRepository {
    override suspend fun getCurrentSession(): DomainResult<AuthSession?> = DomainResult.Success(currentSession)

    override suspend fun requestEmailOtp(email: String): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun verifyEmailOtp(email: String, otpCode: String): DomainResult<AuthSession> = signInResult

    override suspend fun setInitialPassword(password: String): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun listActiveLegalDocuments(locale: AppLocale): DomainResult<List<LegalDocumentRevision>> =
        DomainResult.Success(legalDocuments)

    override suspend fun completeOnboarding(request: CompleteOnboardingRequest): DomainResult<AuthSession> =
        signInResult

    override suspend fun signInWithEmail(email: String, password: String): DomainResult<AuthSession> = signInResult

    override suspend fun requestPasswordRecovery(email: String): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun verifyPasswordRecoveryOtp(email: String, otpCode: String): DomainResult<AuthSession> =
        signInResult

    override suspend fun completePasswordRecovery(newPassword: String): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun cancelPasswordRecovery(): DomainResult<Unit> = DomainResult.Success(Unit)

    override suspend fun signInWithSocialProvider(request: SocialSignInRequest): DomainResult<AuthSession> =
        socialResult

    override suspend fun handlePromoterActivationCallback(
        callbackUrl: String,
    ): DomainResult<PromoterActivationContext> = DomainResult.Failure(DomainError.Validation("error.auth.unused"))

    override suspend fun activatePromoterInvite(
        request: PromoterActivationRequest,
    ): DomainResult<PromoterActivationResult> = DomainResult.Failure(DomainError.Validation("error.auth.unused"))

    override suspend fun deleteAccount(request: AccountDeletionRequest): DomainResult<AccountDeletionOutcome> =
        DomainResult.Success(AccountDeletionOutcome.Deleted)

    override suspend fun signOut(): DomainResult<Unit> = DomainResult.Success(Unit)
}

private fun authSession(status: AccountSetupStatus): AuthSession = AuthSession(
    userId = "user-1",
    email = "user@kwabor.test",
    expiresAtEpochMilliseconds = 1_783_080_000_000,
    accountSetupStatus = status,
)
