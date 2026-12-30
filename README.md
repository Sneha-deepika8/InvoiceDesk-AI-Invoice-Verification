# InvoiceDesk – AI Invoice Extraction and Verification System: Sneha Deepika

## The problem, in my words

A city council's accounts team receives many supplier invoices as PDFs and scanned documents. Employees manually enter invoice details into their payment system. This process takes time and can lead to mistakes, including duplicate payments and incorrect invoice totals.

I built InvoiceDesk to reduce manual data entry by extracting invoice information and checking important details before an invoice is approved.

The goal is to help accounts staff review invoices more efficiently while keeping a human reviewer involved in the final decision.

## Questions I asked (and the answers), and questions I'd still ask

### Questions I considered

1. What invoice formats should the application support?
   - The application is designed to process PDF invoices and scanned documents.

2. Which details are important to extract?
   - Vendor name, invoice number, invoice date, due date, subtotal, tax amount, total amount, and line items.

3. How can duplicate invoices be identified?
   - Compare important invoice information, such as vendor and invoice number.

4. How can calculation errors be identified?
   - Compare the subtotal, tax amount, and total amount.

5. Should invoices be automatically approved?
   - No. Invoices requiring review should be checked by a human before the final decision.

### Questions I'd still ask

- What invoice formats and languages are commonly received?
- What are the council's exact duplicate-detection rules?
- Are there specific tax and rounding rules?
- Should approved invoices integrate with an existing payment system?
- What audit and data-retention requirements must be followed?

## Assumptions I made

- Invoices are uploaded by authorised staff.
- Invoice information may be available as selectable PDF text or scanned images.
- Extracted information can contain errors and should be reviewed.
- Duplicate detection should use invoice details rather than only the uploaded filename.
- Calculation mismatches and missing information should be highlighted.
- A human reviewer makes the final approval or rejection decision.
- AI extraction results are not automatically treated as completely accurate.

## What I built and how to run it

### Project overview

InvoiceDesk is a web-based invoice extraction and verification application.

It allows a user to upload an invoice, extract structured information, review the extracted values, check invoice details, and make a human approval or rejection decision.

### Main technologies

**Backend**
- Java 22
- Spring Boot
- Spring Data JPA
- Hibernate
- Maven
- Apache PDFBox
- Tesseract OCR

**Frontend**
- React
- Vite
- JavaScript
- HTML
- CSS

**Database**
- MySQL

**AI extraction**
- OpenAI API integration
- Mock extraction mode for testing

### Application workflow

1. Upload an invoice document.
2. Extract invoice text from the document.
3. Identify important invoice fields.
4. Display extracted information in the application.
5. Verify invoice totals and identify potential duplicate invoices.
6. Review warnings and extracted information.
7. Allow a human reviewer to approve or reject the invoice.

### How to run the project

**Prerequisites**
- Java 22
- Maven
- Node.js and npm
- MySQL
- Git

**1. Clone the repository**

```bash
git clone https://github.com/YOUR_USERNAME/InvoiceDesk-AI-Invoice-Verification.git
cd InvoiceDesk-AI-Invoice-Verification
```

**2. Create the MySQL database**

```sql
CREATE DATABASE invoice_db;
```

**3. Configure backend environment variables**

Set these variables in your terminal. Replace the database password with your own local password.

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="Sneha@123"
$env:AI_MODE="mock"
```

**4. Start the backend**

```powershell
cd invoice-backend
mvn clean
mvn test
mvn spring-boot:run
```

Backend URL: `http://localhost:8052`

**5. Start the frontend**

Open another terminal:

```powershell
cd invoice-frontend
npm install
npm run dev
```

Frontend URL: `http://localhost:5173`

Keep both backend and frontend running while using the application.

## How I checked it works

I used sample invoice documents to check the application's main workflow.

The testing scenarios included:

- Uploading an invoice with valid information.
- Extracting vendor and invoice details.
- Checking subtotal, tax, and total calculations.
- Testing an invoice with a calculation mismatch.
- Testing a possible duplicate invoice.
- Testing an invoice with missing information.
- Checking the human review and approval workflow.

I also used backend Maven tests to check the application.

## How I used AI tools

I used AI tools as development assistants during the project.

They helped me with:

- Understanding the problem and breaking it into smaller tasks.
- Planning the application structure.
- Exploring invoice extraction approaches.
- Debugging errors during development.
- Improving code and understanding implementation choices.
- Preparing sample invoices and testing scenarios.
- Improving project documentation.

I reviewed and tested the generated suggestions and made changes based on the application's requirements.

## What I'd do next with more time

- Improve extraction accuracy for different invoice layouts.
- Support more scanned document formats and languages.
- Improve duplicate detection using additional invoice information.
- Add stronger authentication and role-based access.
- Add detailed audit history for invoice decisions.
- Improve error handling and automated test coverage.
- Add export and integration features for existing payment systems.



## Application Screenshots

### Dashboard
<img width="1595" height="813" alt="image" src="https://github.com/user-attachments/assets/ba366439-05c9-42e5-8846-3efd6d47c7c1" />

![InvoiceDesk Dashboard]

### Invoice Upload
<img width="1597" height="802" alt="image" src="https://github.com/user-attachments/assets/cc6d1ca6-ac98-4c71-a00b-a7f58c90cc87" />

![Invoice Upload]

### Extracted Invoice Details
<img width="1595" height="813" alt="image" src="https://github.com/user-attachments/assets/24c7b5d2-d2c5-4fc0-b2cd-844a09d1a91f" />

![Extracted Details]

### Duplicate Invoice Detection
<img width="1600" height="878" alt="image" src="https://github.com/user-attachments/assets/54f94818-cb00-4212-8cb5-6dbc43dfa22e" />


![Duplicate Warning]


### Human Review
<img width="1591" height="806" alt="image" src="https://github.com/user-attachments/assets/27d83cb7-a03f-4893-8a7a-f508ffb8f251" />

![Human Review]

## Demo

**Video demonstration:** : https://drive.google.com/file/d/12jmE2BOh0Dbrz3McQN9_dix08ULU7eMP/view?usp=sharing

