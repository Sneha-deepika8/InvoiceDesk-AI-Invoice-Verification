AI INVOICE VERIFICATION - FRONTEND REPLACEMENT

1. Stop the frontend dev server with Ctrl+C in its terminal.
2. Back up your existing invoice-frontend/src folder if you want to keep it.
3. Copy the contents of this folder over your existing invoice-frontend folder.
   Keep your existing node_modules and package-lock.json if present.
4. Confirm src/services/invoiceService.js defaults to:
   http://localhost:8052/api
5. In PowerShell:
   cd D:\Task\ai-invoice-verification\invoice-frontend
   npm install
   npm run dev
6. Open http://localhost:5173
7. Keep the Spring Boot backend running on port 8052 in a separate terminal.

The upload page uploads the file and then calls POST /api/invoices/{id}/extract.
Mock AI mode is a demonstration parser; genuine AI extraction requires a configured API key.
