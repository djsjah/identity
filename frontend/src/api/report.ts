import { ApiError, apiRequestRaw } from "./client";

const REPORT_PATH = "/admin/reports/verification-history";
const PDF_MEDIA_TYPE = "application/pdf";
const DEFAULT_FILE_NAME = "verification-history.pdf";

type ReportFile = {
  content: Blob;
  fileName: string;
};

export const getVerificationHistoryReport = async (
  from: string,
  to: string,
  signal?: AbortSignal,
): Promise<ReportFile> => {
  const params = new URLSearchParams({ from, to });

  const response = await apiRequestRaw(`${REPORT_PATH}?${params}`, {
    headers: { Accept: `${PDF_MEDIA_TYPE}, application/json` },
    signal,
  });

  const contentType = response.headers.get("Content-Type") || "";

  if (contentType.split(";")[0].trim().toLowerCase() !== PDF_MEDIA_TYPE)
    throw new ApiError(0, "Invalid report response");

  const content = await response.blob();

  if (!content.size)
    throw new ApiError(0, "Empty report response");

  const disposition = response.headers.get("Content-Disposition") || "";

  const fileName = disposition.match(/(?:^|;)\s*filename="([^";]+)"/i)?.[1]
    || DEFAULT_FILE_NAME;

  return { content, fileName };
};
