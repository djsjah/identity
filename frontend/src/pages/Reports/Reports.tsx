import { useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { Header } from "../../components/Header/Header";
import { Footer } from "../../components/Footer/Footer";
import { ApiError } from "../../api/client";
import { getVerificationHistoryReport } from "../../api/report";
import { authStore } from "../../store/auth";
import css from "./Reports.module.scss";

const DEFAULT_PERIOD_DAYS = 7;
const PDF_PREVIEW_FRAGMENT = "#view=FitH&navpanes=0";

type ReportPreview = {
  url: string;
  fileName: string;
};

const getUtcDate = (daysAgo = 0) => {
  const date = new Date();
  date.setUTCDate(date.getUTCDate() - daysAgo);
  return date.toISOString().slice(0, 10);
};

export const ReportsPage = () => {
  const { t } = useTranslation();

  const [from, setFrom] = useState(() => getUtcDate(DEFAULT_PERIOD_DAYS - 1));
  const [to, setTo] = useState(() => getUtcDate());

  const [report, setReport] = useState<ReportPreview | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const requestRef = useRef<AbortController | null>(null);
  const today = getUtcDate();

  useEffect(() => {
    return () => requestRef.current?.abort();
  }, []);

  useEffect(() => {
    return () => {
      if (report) URL.revokeObjectURL(report.url);
    };
  }, [report]);

  const resetReport = () => {
    setReport(null);
    setError("");
  };

  const generateReport = async () => {
    if (requestRef.current) return;

    resetReport();

    if (!from || !to || from > to || to > getUtcDate()) {
      setError(t("Reports.invalidPeriod"));
      return;
    }

    const controller = new AbortController();
    requestRef.current = controller;
    setLoading(true);

    try {
      const reportFile = await getVerificationHistoryReport(
        from,
        to,
        controller.signal,
      );

      if (controller.signal.aborted) return;

      setReport({
        url: URL.createObjectURL(reportFile.content),
        fileName: reportFile.fileName,
      });
    } catch (error) {
      if (controller.signal.aborted) return;

      if (error instanceof ApiError) {
        if (error.status === 401) {
          authStore.clearSession();
          return;
        }

        if (error.status === 403) {
          setError(t("Auth.accessDenied"));
          return;
        }

        if (error.status === 400) {
          setError(t("Reports.badRequest"));
          return;
        }
      }

      setError(t("Reports.generationError"));
    } finally {
      requestRef.current = null;

      if (!controller.signal.aborted) setLoading(false);
    }
  };

  return (
    <div className={css.page}>
      <Header alwaysVisible showHomeLink={false} />

      <main className={css.mainContent}>
        <h1 className={css.title}>{t("Reports.title")}</h1>

        <section className={css.container}>
          <h2>{t("Reports.verificationHistory")}</h2>
          <p>{t("Reports.description")}</p>

          <form
            onSubmit={(event) => {
              event.preventDefault();
              void generateReport();
            }}
          >
            <div className={css.fields}>
              <label>
                {t("Reports.from")}

                <input
                  type="date"
                  value={from}
                  max={to || today}
                  required
                  disabled={loading}
                  onChange={(event) => {
                    setFrom(event.target.value);
                    resetReport();
                  }}
                />
              </label>

              <label>
                {t("Reports.to")}

                <input
                  type="date"
                  value={to}
                  min={from || undefined}
                  max={today}
                  required
                  disabled={loading}
                  onChange={(event) => {
                    setTo(event.target.value);
                    resetReport();
                  }}
                />
              </label>
            </div>

            <div className={css.actions}>
              <button type="submit" disabled={loading}>
                {t(loading ? "Reports.generating" : "Reports.generate")}
              </button>

              {report && (
                <a
                  className={css.download}
                  href={report.url}
                  download={report.fileName}
                >
                  {t("Reports.download")}
                </a>
              )}
            </div>
          </form>

          {error && (
            <p className={css.error} role="alert">
              {error}
            </p>
          )}
        </section>

        {report && (
          <section className={css.preview}>
            <h2>{t("Reports.preview")}</h2>

            <iframe
              src={`${report.url}${PDF_PREVIEW_FRAGMENT}`}
              title={t("Reports.preview")}
            />

            <p>{t("Reports.previewHint")}</p>
          </section>
        )}
      </main>

      <Footer />
    </div>
  );
};
