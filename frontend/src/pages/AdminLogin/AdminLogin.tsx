import { useState } from "react";
import { observer } from "mobx-react-lite";
import { Link, Navigate, useLocation } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { authStore } from "../../store/auth";
import { validationStore } from "../../store/validation";
import { Footer } from "../../components/Footer/Footer";
import css from "./AdminLogin.module.scss";

const DEFAULT_REDIRECT_PATH = "/reports";

export const AdminLoginPage = observer(() => {
  const { t } = useTranslation();
  const location = useLocation();

  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const returnTo = location.state?.returnTo;

  const redirectPath =
    typeof returnTo === "string" &&
    returnTo.startsWith("/") &&
    !returnTo.startsWith("//") &&
    !returnTo.includes("\\") &&
    !returnTo.startsWith("/admin/login")
      ? returnTo
      : DEFAULT_REDIRECT_PATH;

  const handleSubmit = async (event: React.FormEvent) => {
    event.preventDefault();

    if (submitting) return;

    setSubmitting(true);
    setError("");

    try {
      await authStore.login(username, password, false);

      validationStore.reset();
      setPassword("");

      if (authStore.user?.role !== "ADMIN") {
        setError(t("AdminLogin.accessDenied"));
      }
    } catch (error) {
      setError(
        error instanceof Error ? error.message : t("Auth.signInError"),
      );
    } finally {
      setSubmitting(false);
    }
  };

  if (!authStore.initialized) return null;

  if (authStore.user?.role === "ADMIN")
    return <Navigate to={redirectPath} replace />;

  return (
    <div className={css.page}>
      <main className={css.mainContent}>
        <Link to="/" className={css.logo}>
          <img src="/I-Dentity.svg" alt="I-Dentity" />
        </Link>

        <section className={css.container}>
          <h1>{t("AdminLogin.title")}</h1>
          <p className={css.description}>
            {t("AdminLogin.description")}
          </p>

          <form onSubmit={handleSubmit}>
            <input
              type="text"
              className={css.input}
              placeholder={t("Auth.login")}
              aria-label={t("Auth.login")}
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              autoComplete="username"
              minLength={5}
              maxLength={50}
              disabled={submitting}
              autoFocus
              required
            />

            <input
              type="password"
              className={css.input}
              placeholder={t("Auth.password")}
              aria-label={t("Auth.password")}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              autoComplete="current-password"
              maxLength={72}
              disabled={submitting}
              required
            />

            {error && (
              <p className={css.error} role="alert">
                {error}
              </p>
            )}

            <button
              type="submit"
              className={css.button}
              disabled={submitting}
            >
              {t(submitting ? "AdminLogin.signingIn" : "Auth.signIn")}
            </button>
          </form>

          <Link to="/" className={css.backLink}>
            {t("Result.backHome")}
          </Link>
        </section>
      </main>

      <Footer />
    </div>
  );
});
