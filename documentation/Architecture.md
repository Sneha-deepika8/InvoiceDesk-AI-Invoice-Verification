# Architecture

## Layers
React pages call Axios services. Spring controllers expose REST endpoints. Services contain upload, extraction, duplicate, verification and approval rules. Spring Data repositories persist entities in MySQL.

## Upload and extraction
The upload endpoint validates extension and empty content, stores the original file under a generated safe name, and records its path. PDFBox reads text from digital PDFs. If the PDF has no meaningful text, pages are rendered and sent to Tesseract. JPG/PNG files are sent directly to Tesseract.

## AI extraction
Extracted text is sent to an OpenAI-compatible chat completion endpoint when `AI_MODE=openai`. The prompt requests a fixed JSON shape and null for unknown values. In mock mode, only clearly labelled `key: value` lines are recognized. Extraction errors are returned to the user for retry.

## Verification and duplicate checks
The verification service checks required fields, amount arithmetic and line item totals. Duplicate detection checks vendor/invoice number and date/total. A duplicate receives HIGH risk. Other missing or inconsistent data receives NEEDS_REVIEW.

## Human decision
Only a clerk action can approve or reject. Approval requires LOW risk and no duplicate flag. No payment integration exists.

## Database relationships
One vendor has many invoices; one invoice has many line items, verification results and audit logs; users can upload invoices and create audit actions.
