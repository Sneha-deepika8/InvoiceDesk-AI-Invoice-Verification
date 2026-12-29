# AI Invoice Extraction and Verification System

A beginner-friendly Java Full Stack project for uploading invoices, extracting fields, checking duplicates and totals, and requiring a human decision before approval.

## Stack
- Backend: Java 17, Spring Boot 3.3, Spring Web, Data JPA, Validation, MySQL, PDFBox
- OCR: Tesseract command-line application (installed separately)
- AI: OpenAI-compatible Chat Completions API, configured by environment variables
- Frontend: React, Vite, Bootstrap, Axios, React Router

## What is implemented
- PDF/JPG/PNG upload with size/type checks and local file storage
- Digital PDF text extraction with PDFBox; OCR fallback for scanned PDFs and images
- AI extraction with a fixed JSON response shape; local mock extraction mode when no API key is configured
- Invoice and line-item persistence
- Duplicate checks by vendor + invoice number, plus date + total warning
- Verification for required fields and subtotal + tax calculation
- Dashboard counts, invoice history, invoice details, editing, verify, approve and reject
- Audit log records for major actions
- Tests for verification and duplicate detection

**Human approval rule:** AI never approves or pays an invoice. Approval is blocked while duplicate or high-risk verification issues remain.

## Requirements
- JDK 17+
- Maven 3.9+
- Node.js 18+
- MySQL 8+
- Tesseract OCR (only needed for scanned PDFs and images)

## 1. Create the database
Start MySQL and run:
```sql
CREATE DATABASE invoice_db;
```
Hibernate creates/updates tables on startup. For a manual schema, see `database/schema.sql`.

## 2. Configure backend
Copy `invoice-backend/.env.example` values into your terminal environment or IDE run configuration.
Set MySQL credentials. To use real AI, set `AI_API_KEY` and `AI_MODE=openai`.
Without a key, `AI_MODE=mock` is used for local demonstration; the mock parser extracts simple labelled text only and does not invent values.

Example (PowerShell):
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/invoice_db"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:AI_MODE="mock"
$env:UPLOAD_DIR="./uploads"
cd invoice-backend
mvn spring-boot:run
```
Backend: `http://localhost:8080`

### OCR setup
Install Tesseract and ensure `tesseract` is available in PATH. On Windows, install the Tesseract OCR application and add its installation folder to PATH. Configure `TESSERACT_COMMAND` if the executable has another path.
For scanned PDFs, the application converts PDF pages to images with PDFBox rendering before OCR.

## 3. Run frontend
```powershell
cd invoice-frontend
npm install
npm run dev
```
Open the Vite URL shown in the terminal (normally `http://localhost:5173`).

## Environment variables
| Variable | Default | Purpose |
|---|---|---|
| DB_URL | jdbc:mysql://localhost:3306/invoice_db | MySQL JDBC URL |
| DB_USERNAME | root | MySQL username |
| DB_PASSWORD | blank | MySQL password |
| UPLOAD_DIR | ./uploads | Local invoice file directory |
| MAX_FILE_SIZE | 10MB | Upload limit |
| AI_MODE | mock | `mock` or `openai` |
| AI_API_KEY | blank | AI provider key |
| AI_MODEL | gpt-4o-mini | OpenAI model |
| AI_BASE_URL | https://api.openai.com/v1 | OpenAI-compatible API base |
| TESSERACT_COMMAND | tesseract | Tesseract executable |
| VERIFICATION_TOLERANCE | 0.02 | Allowed amount difference |

## Main API endpoints
| Method | Endpoint |
|---|---|
| POST | /api/invoices/upload |
| GET | /api/invoices |
| GET | /api/invoices/{id} |
| GET | /api/invoices/{id}/file |
| POST | /api/invoices/{id}/extract |
| PUT | /api/invoices/{id} |
| POST | /api/invoices/{id}/verify |
| POST | /api/invoices/{id}/approve |
| POST | /api/invoices/{id}/reject |
| GET | /api/dashboard/stats |

The API uses a local demo clerk record created at startup for upload/audit attribution. This is a development shortcut, not production authentication. Add Spring Security and real login/role checks before real deployment.

## Project structure
- `invoice-backend`: REST API, persistence, extraction and verification logic
- `invoice-frontend`: React UI
- `database/schema.sql`: six-table schema
- `documentation`: assumptions, architecture and verification-log template

## Limitations / honest status
- Real AI mode requires an API key and network access.
- OCR requires Tesseract installed separately.
- Mock AI mode is for local workflow testing and may not understand arbitrary invoice layouts.
- The verification log is a template until you run the listed scenarios with real sample files.
- Local uploads are not durable on ephemeral hosting. Use persistent disk or object storage for deployment.
- This package is source code; it has not been deployed. Run it locally and test with your own MySQL/Tesseract/API configuration.
