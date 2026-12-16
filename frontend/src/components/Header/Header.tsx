import { useState, useEffect, RefObject } from "react";
import Logo from "./Logo.svg?react";
import css from "./Header.module.scss";
import { observer } from "mobx-react-lite";
import { authStore } from "../../store/auth";
import { validationStore } from "../../store/validation";
import { Link, useNavigate } from "react-router-dom";
import { useTranslation } from "react-i18next";

type HeaderProps = {
  alwaysVisible: boolean;
  showHomeLink?: boolean;
  dependencyBlock?: RefObject<HTMLElement | null>;
};

export const Header = observer(function Header({
  alwaysVisible,
  showHomeLink = true,
  dependencyBlock,
}: HeaderProps) {
  const [scrolledPastHero, setScrolledPastHero] = useState(false);
  const [loggingOut, setLoggingOut] = useState(false);
  const [error, setError] = useState("");
  const navigate = useNavigate();
  const { t } = useTranslation();

  const isAdmin = authStore.user?.role === "ADMIN";

  useEffect(() => {
    if (alwaysVisible) return;

    const handleScroll = () => {
      const heroHeight = dependencyBlock?.current?.clientHeight || 300;
      setScrolledPastHero(window.scrollY > heroHeight - 50);
    };

    const frame = window.requestAnimationFrame(handleScroll);
    window.addEventListener("scroll", handleScroll, { passive: true });
    window.addEventListener("resize", handleScroll);

    return () => {
      window.cancelAnimationFrame(frame);
      window.removeEventListener("scroll", handleScroll);
      window.removeEventListener("resize", handleScroll);
    };
  }, [alwaysVisible, dependencyBlock]);

  const logOut = async () => {
    if (loggingOut) return;

    const redirectPath = isAdmin ? "/admin/login" : "/";

    setLoggingOut(true);
    setError("");

    try {
      await authStore.logout();
      validationStore.reset();
      navigate(redirectPath, { replace: true });
    } catch (error) {
      setError(error instanceof Error ? error.message : t("Auth.signOutError"));
    } finally {
      setLoggingOut(false);
    }
  };

  if (!alwaysVisible && !scrolledPastHero && !isAdmin) return null;

  return (
    <header className={css.Header}>
      {showHomeLink ? (
        <Link className={css.logo} to="/" aria-label="I-Dentity">
          <Logo className={css.logoSvg} />
        </Link>
      ) : (
        <span className={css.logo}>
          <Logo className={css.logoSvg} />
        </span>
      )}

      <div className={css.actions}>
        {authStore.isAuthenticated ? (
          <>
            <span className={css.welcome}>{t("Header.loggedIn")}</span>

            {isAdmin && (
              <Link className={css.reports} to="/reports">
                {t("Header.reports")}
              </Link>
            )}

            <button onClick={() => authStore.setSettingsModalOpen(true)}>
              {t("Header.settings")}
            </button>

            <button
              className={css.logout}
              onClick={() => void logOut()}
              disabled={loggingOut}
            >
              {t("Header.signOut")}
            </button>
          </>
        ) : (
          <>
            <button
              className={css.login}
              onClick={() => authStore.setAuthModalMode("login")}
              disabled={!authStore.initialized}
            >
              {t("Header.signIn")}
            </button>

            <button
              className={css.register}
              onClick={() => authStore.setAuthModalMode("register")}
              disabled={!authStore.initialized}
            >
              {t("Header.signUp")}
            </button>
          </>
        )}

        {error && (
          <span className={css.actionError} role="alert">
            {error}
          </span>
        )}
      </div>
    </header>
  );
});
