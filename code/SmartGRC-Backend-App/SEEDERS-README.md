# SmartGRC Seeders Documentation

This document describes all seeders available for testing the implemented use cases.

## Seeder Execution Order

Seeders run in the following order (via `@Order` annotation):

1. **UserDataSeeder** (`@Order(1)`) - Users, Roles, Permissions
2. **StandardDataSeeder** (`@Order(2)`) - Standards & Requirements (UC-P2, UC-P3)
3. **ControlDataSeeder** (`@Order(3)`) - Controls & Mappings (UC-C1)
4. **ProgramDataSeeder** (`@Order(4)`) - Programs, Standard Mappings, Cross-Mappings (UC-P1, UC-P4)

## Use Case Coverage

### UC-P1: Create and Maintain GRC Programs & Standards
**Seeder:** `ProgramDataSeeder`

**Data Created:**
- 2 Programs:
  - "Information Security Management System (ISMS)" - Active program
  - "Multi-Standard Compliance Program" - Active program
- Standard mappings:
  - ISMS Program → ISO 27001, ISO 27002
  - Compliance Program → ISO 27001, SOC 2, PCI DSS

**Test Scenarios:**
- View programs with linked standards
- Add/remove standards from programs
- Manage requirements within standards

### UC-P2: Create & Manage Standards / Frameworks
**Seeder:** `StandardDataSeeder`

**Data Created:**
- 5 Standards:
  - ISO/IEC 27001 (2022) - FRAMEWORK
  - ISO/IEC 27002 (2022) - FRAMEWORK
  - SOC 2 Type II (2022) - FRAMEWORK
  - PCI DSS (4.0) - REGULATION
  - NIST Cybersecurity Framework (2.0) - FRAMEWORK
- Multiple requirements per standard with unique codes

**Test Scenarios:**
- Create/edit standards
- Add/edit requirements
- Activate/deactivate standards
- Test unique requirement code validation

### UC-P3: Import Standard Templates
**Seeder:** Sample CSV file + `StandardDataSeeder`

**Sample CSV:** `src/main/resources/sample-standards-import.csv`

**CSV Format:**
```csv
Standard Name,Standard Code,Standard Type,Standard Version,Standard Source,Standard Description,Requirement Code,Requirement Title,Requirement Description,Requirement Category
```

**Test Scenarios:**
1. Upload `sample-standards-import.csv`
2. Auto-detect field mappings
3. Validate import
4. Execute dry-run
5. Execute real import

**Expected Results:**
- Creates new standards if they don't exist
- Creates requirements for each standard
- Validates duplicate codes
- Shows validation errors if any

### UC-P4: Map Standards to Programs (Cross-Mappings)
**Seeder:** `ProgramDataSeeder`

**Data Created:**
- Cross-mappings between requirements from different standards:
  - ISO 27001 A.5.1 ↔ ISO 27002 "5" (EQUIVALENT)
  - ISO 27001 A.5.2 ↔ ISO 27002 "8" (SIMILAR)

**Test Scenarios:**
- View cross-mappings in Programs page
- Use "Find Overlaps" to discover similar requirements
- Create manual cross-mappings
- Remove cross-mappings (preserves history)

### UC-C1: Manage Control Library and Map to Standards
**Seeder:** `ControlDataSeeder`

**Data Created:**
- 5 Controls with different statuses:
  - CTRL-AC-01: Access Control Policy (ACTIVE) - mapped to A.5.1, A.5.2
  - CTRL-LM-01: Least Privilege User Access (ACTIVE) - mapped to A.6.1
  - CTRL-NET-01: Network Firewall Configuration (ACTIVE)
  - CTRL-SEC-01: Security Awareness Training (DRAFT)
  - CTRL-LEGACY-01: Legacy Password Policy (DEPRECATED) - mapped to A.5.1

**Test Scenarios:**
- Create controls with all fields
- Update control lifecycle (Draft → Active → Deprecated)
- Map controls to standard requirements
- Test deprecated control mapping restriction
- Test duplicate mapping prevention

## Default Users

Created by `UserDataSeeder`:

| Username | Password | Role | Use Case Access |
|----------|----------|------|-----------------|
| admin | Admin@123 | SUPER_ADMIN | All use cases |
| grc_admin | GrcAdmin@123 | GRC_ADMIN | UC-P1, UC-P2, UC-P3, UC-P4, UC-C1 |
| compliance | Compliance@123 | COMPLIANCE_OFFICER | UC-P1, UC-P2, UC-P3, UC-P4, UC-C1 |
| risk_manager | Risk@123 | RISK_MANAGER | Limited access |
| auditor | Auditor@123 | AUDITOR | Read-only |

## Running Seeders

Seeders run automatically on application startup if the database is empty.

To reset and re-seed:
1. Drop/create database OR truncate tables
2. Restart the Spring Boot application
3. Seeders will execute in order

## Sample CSV Import (UC-P3)

**File Location:** `src/main/resources/sample-standards-import.csv`

**Usage:**
1. Navigate to Standards Management page
2. Click "Import" button
3. Upload `sample-standards-import.csv`
4. Field mappings will be auto-detected
5. Validate → Dry Run → Execute Import

**CSV Contains:**
- 13 rows of standards and requirements
- Mix of ISO 27001, ISO 27002, SOC 2, and PCI DSS
- Ready for testing import validation and execution

## Testing Checklist

### UC-P1 Testing
- [ ] View programs list
- [ ] Create new program
- [ ] Add standards to program
- [ ] Remove standards from program
- [ ] View program standards

### UC-P2 Testing
- [ ] View standards list
- [ ] Create new standard
- [ ] Add requirements to standard
- [ ] Edit requirements
- [ ] Activate/deactivate standard
- [ ] Test unique requirement code validation

### UC-P3 Testing
- [ ] Upload sample CSV
- [ ] Auto-detect field mappings
- [ ] Validate import (should show valid/invalid rows)
- [ ] Execute dry-run
- [ ] Execute real import
- [ ] Verify imported standards and requirements

### UC-P4 Testing
- [ ] View cross-mappings in program details
- [ ] Use "Find Overlaps" feature
- [ ] Create manual cross-mapping
- [ ] View existing cross-mappings
- [ ] Remove cross-mapping (soft delete)

### UC-C1 Testing
- [ ] View control library
- [ ] Create control with all fields
- [ ] Edit control
- [ ] Change control status (Draft → Active → Deprecated)
- [ ] Map control to requirements
- [ ] Test deprecated control mapping restriction
- [ ] View control mappings

## Notes

- All seeders check if data already exists and skip if found
- Seeders are idempotent (safe to run multiple times)
- Cross-mappings require programs with at least 2 standards
- Deprecated controls preserve existing mappings but cannot accept new ones
- Sample CSV can be modified for different import scenarios

