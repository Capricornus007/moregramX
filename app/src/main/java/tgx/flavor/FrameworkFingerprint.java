package tgx.flavor;

import org.thunderdog.challegram.core.BiometricAuthentication;

/** No-op flavor for the only built variant (latest, minSdk 33): mirrors upstream sinceQ passthrough. */
public final class FrameworkFingerprint {
  private FrameworkFingerprint () { }

  public static int canAuthenticate (int status) {
    return status;
  }

  public static BiometricAuthentication.Authenticator authenticator (
    boolean strong, BiometricAuthentication.Callback callback, Runnable onComplete
  ) {
    return null;
  }
}
