# Project Implementation Plan: Web-Based Tour and Tourism Management System
**Organization:** Island Trails Lanka (Pvt) Ltd  
**Academic Module:** Software Engineering | SE2030 / IT2030  
**Institution:** Sri Lanka Institute of Information Technology (SLIIT)  
**Project Group / Reference:** 2026-Y2-S1-KU-08 / 2026-SKU-08  
**Document Version:** 1.0.0 (Comprehensive Master Plan)  
**Status:** Approved for Implementation & Evaluation  

---

# 1. Executive Summary & Project Scope

## 1.1 Executive Overview
Island Trails Lanka (Pvt) Ltd is an inbound tour operator specializing in bespoke travel, cultural excursions, wildlife safaris, and transport solutions across Sri Lanka. The objective of this project is to develop and deploy a comprehensive, enterprise-grade, web-based Tour and Tourism Management System.

The application replaces disjointed manual operations, spreadsheet-based booking records, and uncoordinated communications with an integrated, automated enterprise solution. The system incorporates centralized tour catalog management, dynamic resource scheduling with intelligent conflict detection, bespoke trip request quotation generation, end-to-end payment and invoice processing, automated multi-department customer support ticketing, and rigorous role-based access control with security auditing.

## 1.2 Academic Context & Group Member Ownership
* **Institution:** Sri Lanka Institute of Information Technology (SLIIT)
* **Course:** B.Sc. (Hons) in Information Technology
* **Module:** Software Engineering (SE2030 / IT2030)
* **Lab Submission:** Lab 03 - Use Case Scenarios & Implementation Plan
* **Group Reference:** 2026-Y2-S1-KU-08 (Database: `2026-SKU-08` / `islandtrails`)

### Team Member Assignment & Responsibility Matrix

| Member Name | Student ID | Assigned Functional Module | Managed Use Cases | Key Architectural Responsibilities |
| :--- | :--- | :--- | :--- | :--- |
| **K.J. Jaswinth** | IT25100569 | **1. Tour & Package Management** | UC#1, UC#2 | Package catalog, search/filtering, multi-part media upload, draft/publish lifecycle, verified reviews. |
| **M.H.M. Basith** | IT25100552 | **2. Booking & Resource Availability** | UC#3, UC#4, UC#17 | Resource catalog & cost management, conflict detection engine, booking placement, schedule reservations. |
| **M.K.P.P Ranawake** | IT25100561 | **3. Trip Planning & Quotation** | UC#5, UC#6, UC#7 | Custom trip requests, quotation builder, versioned revisions, profit margin calculations, booking conversion. |
| **H.M.M.P Herath** | IT25100559 | **4. Payment & Invoicing** | UC#8, UC#9 | Gateway simulation, idempotency guard, tax invoice auto-generation (`INV-YYYY-XXXX`), refund workflow. |
| **S.M.L.M.B Senanayake** | IT25100585 | **5. Customer Communication & Support** | UC#10, UC#11 | Support tickets, automated rule-based routing, SLA prioritization, CRO threaded discussion, status lifecycle. |
| **H.M.T.D Herath** | IT25100644 | **6. User & Account Management** | UC#12, UC#13, UC#14, UC#15, UC#16, UC#18 | Customer registration, login & RBAC session handling, password reset, staff provisioning, global profit margin. |

* **Course:** B.Sc. (Hons) in Information Technology
* **Module:** Software Engineering (SE2030 / IT2030)
* **Project Reference:** 2026-Y2-S1-KU-08 (Database: `2026-SKU-08`)
* **Methodology:** Layered Object-Oriented Software Engineering utilizing the Boundary-Controller-Entity (BCE) pattern, Spring Boot MVC architecture, and Test-Driven Development (TDD).

## 1.3 System Actors & Stakeholder Matrix
The platform defines seven primary human and system actors interacting across dedicated functional interfaces:

| Actor | Category | Primary Responsibilities & Permissions |
| :--- | :--- | :--- |
| **Customer** | External | Browses published tours, submits custom trip requests, reviews and approves itemized quotations, makes card payments, tracks booking status, submits customer service tickets, and writes verified package reviews. |
| **Tour Operations Manager** | Internal Staff (`ROLE_TOUR_OPS_MANAGER`) | Manages standard tour packages (drafting, editing, media upload), registers operational resources (vehicles, drivers, guides, hotel rooms), updates resource unit costs, monitors resource schedules, and handles resource reallocation. |
| **General Manager** | Internal Staff (`ROLE_ADMIN` / `ROLE_GM`) | Performs managerial oversight, reviews proposed packages, authorizes package publication, and reviews system-wide revenue and operational metrics. |
| **Travel Consultant** | Internal Staff (`ROLE_TRAVEL_CONSULTANT`) | Evaluates incoming custom trip requests, queries real-time resource costs and profit margins, builds itemized quotations, issues quotations to clients, and converts approved quotations into bookable packages and bookings. |
| **Finance Officer** | Internal Staff (`ROLE_FINANCE_OFFICER`) | Audits incoming payment transactions, accesses auto-generated invoices, reviews customer refund requests, executes refund approvals/rejections, and monitors financial reconciliation. |
| **Customer Relations Officer (CRO)** | Internal Staff (`ROLE_CUSTOMER_RELATIONS_OFFICER`) | Manages the customer support queue, reviews automated ticket routing assignments, replies to customer complaints and inquiries, advances ticket statuses, and manages resolutions. |
| **IT Systems Manager / Admin** | System Admin (`ROLE_IT_SYSTEMS_OFFICER` / `ROLE_ADMIN`) | Provisions and deactivates staff accounts, configures system parameters (e.g., default profit margins), configures password policies, monitors system security, and reviews immutable user action audit logs. |

---

# 2. System Architecture & Technology Stack

## 2.1 Architectural Paradigm: Layered MVC & BCE Pattern
The application is engineered according to the **Boundary-Controller-Entity-Repository (BCER)** architectural model, maintaining clean separation of concerns:

```
+-----------------------------------------------------------------------------------+
|                            PRESENTATION / BOUNDARY LAYER                         |
|  Thymeleaf 3 Templates (HTML5, Bootstrap 5 / Tailwind CSS, JavaScript, CSS3)      |
|  Form DTOs with JSR-380 Validation (@Valid, @NotNull, @NotBlank, BindingResult)   |
+---------------------------------------------------------^-------------------------+
                                                          | HTTP GET/POST (PRG Pattern)
+---------------------------------------------------------v-------------------------+
|                               CONTROLLER / ADAPTER LAYER                          |
|  Spring MVC Controllers (@Controller, @RequestMapping, @PreAuthorize)            |
|  Route Mapping, Session Context Extraction, Flash Attributes Handling             |
+---------------------------------------------------------^-------------------------+
                                                          | Java Method Invocations
+---------------------------------------------------------v-------------------------+
|                                BUSINESS / SERVICE LAYER                           |
|  Spring Service Beans (@Service, @Transactional)                                  |
|  Conflict Detection Engine, Quotation & Cost Calculation Utilities, Image Handler |
|  Security Authorization & Cryptography (@Autowired PasswordEncoder)               |
+---------------------------------------------------------^-------------------------+
                                                          | Spring Data JPA
+---------------------------------------------------------v-------------------------+
|                              DATA ACCESS / REPOSITORY LAYER                       |
|  Spring Data JPA Repositories (@Repository, JpaRepository<T, ID>)                 |
|  Custom Derived Queries, JPQL Overlapping Date Evaluations, Cascade Logic         |
+---------------------------------------------------------^-------------------------+
                                                          | Hibernate 6 / JDBC
+---------------------------------------------------------v-------------------------+
|                                     PERSISTENCE LAYER                             |
|  Microsoft SQL Server (Dialect: org.hibernate.dialect.SQLServerDialect)           |
|  16 Relational Tables, Constraints, Foreign Keys, Clustered Indices               |
+-----------------------------------------------------------------------------------+
```

## 2.2 Comprehensive Technology Stack

| Architectural Layer | Technology Selection | Version | Purpose & Strategic Rationale |
| :--- | :--- | :--- | :--- |
| **Runtime Environment** | Java Development Kit (JDK) | OpenJDK 17 LTS | Modern LTS Java language features, sealed classes, records, and performance enhancements. |
| **Core Framework** | Spring Boot | 3.3.3 | Enterprise micro-framework providing dependency injection, embedded Tomcat 10, auto-configuration, and starter dependencies. |
| **Security Framework** | Spring Security | 6.3.3 | Interceptor-based filter chain, BCrypt cryptographic hashing, session protection, CSRF defense, and method-level RBAC (`@PreAuthorize`). |
| **Templating Engine** | Thymeleaf & Security Extras | 3.1.2 | Server-side template rendering matching SE2030 requirements, with dynamic DOM binding and conditional security tags (`sec:authorize`). |
| **Validation Layer** | Hibernate Validator / Jakarta EE | 8.0.1 | Declarative declarative constraint validation enforcing input cleanliness on Data Transfer Objects. |
| **ORM / Data Access** | Spring Data JPA / Hibernate ORM | 6.5.2 | Object-relational mapping, automatic query generation, optimistic concurrency, and declarative transaction demarcation (`@Transactional`). |
| **Primary Database** | Microsoft SQL Server | 2019/2022 | Enterprise ACID-compliant relational database (Database: `2026-SKU-08`) using official Microsoft JDBC driver (`mssql-jdbc`). |
| **Testing Database** | H2 Database Engine | 2.2.224 | Fast, in-memory SQL relational database utilized for isolated unit testing and CI test profiles without external DB dependencies. |
| **Build & Dependency Tool** | Apache Maven | 3.9+ | Declarative build lifecycle, dependency resolution, Surefire test runner, and executable JAR packaging. |
| **Version Control & Modeling** | Git, GitHub & Draw.io | - | Source code version control, collaborative branch management, and standard UML 2.5 sequence / EER architectural diagramming. |

---

# 3. Database Architecture & Relational Data Model

## 3.1 Relational Schema Overview (16 Core Tables)
The underlying database `2026-SKU-08` is hosted on Microsoft SQL Server, structured across 16 interconnected relational tables strictly adhering to Third Normal Form (3NF):

```
+-------------------+           +-------------------+           +----------------------+
|       users       |<----+     |     packages      |<----+     |      resources       |
| (Authentication)  |     |     |  (Tour Catalog)   |     |     | (Vehicles/Guides/etc)|
+---------+---------+     |     +---------+---------+     |     +----------+-----------+
          |               |               |                   |                |
          | 1:N           | 1:N           | 1:N               | 1:N            | 1:N
          v               |               v                   |                v
+---------+---------+     |     +---------+---------+         |     +----------+-----------+
|   user_actions    |     |     |      reviews      |         |     | resource_assignments |
|   (Audit Logs)    |     |     +-------------------+         |     | (Conflict Engine)    |
+-------------------+     |                                   |     +----------+-----------+
                          |                                   |                |
+-------------------+     |     +-------------------+         |                |
|  system_configs   |     |     |   trip_requests   |         |                |
| (System Margins)  |     |     | (Custom Requests) |         |                |
+-------------------+     |     +---------+---------+         |                |
                          |               |                   |                |
                          |               | 1:N               |                |
                          |               v                   |                |
                          |     +---------+---------+         |                |
                          |     |    quotations     |         |                |
                          |     +---------+---------+         |                |
                          |               |                   |                |
                          |               | 1:N               |                |
                          |               v                   |                |
                          |     +---------+---------+         |                |
                          |     |  quotation_lines  |         |                |
                          |     +-------------------+         |                |
                          |                                   |                |
                          +---------------+                   |                |
                                          |                   |                |
                                          v                   |                |
                                +---------+---------+         |                |
                                |     bookings      |---------+----------------+
                                +----+---------+----+
                                     |         |
                                 1:1 |     1:N | 1:N
                                     v         v
                         +-----------+-+     +-+-------------+
                         |  payments   |     |    refunds    |
                         +-------+-----+     +---------------+
                                 |
                             1:1 |
                                 v
                         +-------+-----+     +---------------+     +------------------+
                         |  invoices   |     |    tickets    |---->|  ticket_replies  |
                         +-------------+     |  (Support)    | 1:N | (Thread History) |
                                             +---------------+     +------------------+
```

## 3.2 Relational Entity Dictionary & Integrity Rules

| # | Table Name | Primary Key | Foreign Keys & Target Entities | Key Attributes & Enums | Cascade & Integrity Constraints |
| :- | :--- | :--- | :--- | :--- | :--- |
| **1** | `users` | `id` (BIGINT IDENTITY) | None | `email` (UNIQUE), `name`, `password_hash`, `role` (`CUSTOMER`, `TOUR_OPS_MANAGER`, `TRAVEL_CONSULTANT`, `FINANCE_OFFICER`, `CUSTOMER_RELATIONS_OFFICER`, `IT_SYSTEMS_OFFICER`), `status` (`ACTIVE`, `DEACTIVATED`) | Account suspension prevents authentication without cascading record destruction. |
| **2** | `user_actions` | `id` (BIGINT IDENTITY) | `user_id` $
ightarrow$ `users(id)` (NULLable) | `action` (VARCHAR), `delta` (TEXT), `ip_address`, `timestamp` | Append-only immutable compliance ledger. No updates or deletions permitted. |
| **3** | `system_configs` | `config_key` (VARCHAR) | None | `config_value`, `description`, `updated_by` | Dynamic configuration table storing operational margins (e.g., `DEFAULT_PROFIT_MARGIN = 15.00`). |
| **4** | `packages` | `id` (BIGINT IDENTITY) | `created_by` $
ightarrow$ `users(id)` | `name`, `destination`, `base_price`, `duration_days`, `status` (`DRAFT`, `PUBLISHED`, `INACTIVE`), `origin` (`BROWSABLE`, `FROM_QUOTATION`), `image_data` | Soft-deleted via `status = 'INACTIVE'` to protect historical booking relationships. |
| **5** | `reviews` | `id` (BIGINT IDENTITY) | `package_id` $
ightarrow$ `packages(id)`, `customer_id` $
ightarrow$ `users(id)`, `booking_id` $
ightarrow$ `bookings(id)` | `rating` (1-5), `comment`, `staff_response`, `created_at` | Verified review rule: customer must hold a confirmed booking for the package. |
| **6** | `resources` | `id` (BIGINT IDENTITY) | None | `resource_type` (`VEHICLE`, `GUIDE`, `HOTEL_ROOM`, `ACTIVITY`), `name`, `unit_cost`, `status` (`ACTIVE`, `INACTIVE`), `plate_number`, `seat_capacity` | Deactivated via `status = 'INACTIVE'` so existing assignments remain auditable. |
| **7** | `resource_assignments`| `id` (BIGINT IDENTITY) | `resource_id` $
ightarrow$ `resources(id)`, `package_id` $
ightarrow$ `packages(id)`, `booking_id` $
ightarrow$ `bookings(id)` | `start_date`, `end_date`, `status` (`RESERVED`, `CONFIRMED`, `AVAILABLE`, `RELEASED`) | Evaluated by `ConflictDetectionService` via range intersection algorithms. |
| **8** | `trip_requests` | `id` (BIGINT IDENTITY) | `customer_id` $
ightarrow$ `users(id)` | `budget`, `start_date`, `end_date`, `interests`, `number_of_travelers`, `status` (`SUBMITTED`, `UNDER_REVIEW`, `QUOTED`, `ACCEPTED`, `CONVERTED_TO_BOOKING`) | Master customer inquiry entity initiating custom trip workflows. |
| **9** | `quotations` | `id` (BIGINT IDENTITY) | `trip_request_id` $
ightarrow$ `trip_requests(id)`, `consultant_id` $
ightarrow$ `users(id)` | `base_subtotal`, `profit_margin_percent`, `total_cost`, `quotation_version`, `status` (`DRAFT`, `SENT`, `APPROVED`, `REJECTED`, `CONVERTED`) | Versioned quotation records representing consultant pricing proposals. |
| **10** | `quotation_lines` | `id` (BIGINT IDENTITY) | `quotation_id` $
ightarrow$ `quotations(id)`, `resource_id` $
ightarrow$ `resources(id)` | `quantity`, `unit_cost`, `line_cost`, `activity_description`, `sequence` | `ON DELETE CASCADE` on `quotation_id`. Itemized line cost = unit_cost * quantity. |
| **11** | `bookings` | `id` (BIGINT IDENTITY) | `customer_id` $
ightarrow$ `users(id)`, `package_id` $
ightarrow$ `packages(id)` | `booking_date`, `start_date`, `end_date`, `total_price`, `number_of_travelers`, `status` (`PENDING_PAYMENT`, `CONFIRMED`, `ONGOING`, `COMPLETED`, `CANCELLED`) | Core operational transaction linking customer to tour package and resource schedule. |
| **12** | `payments` | `id` (BIGINT IDENTITY) | `booking_id` $
ightarrow$ `bookings(id)` (UNIQUE), `customer_id` $
ightarrow$ `users(id)` | `amount`, `method` (`CREDIT_CARD`, `DEBIT_CARD`, etc.), `transaction_id`, `status` (`PENDING`, `VERIFIED`, `DECLINED`) | Unique constraint on `booking_id` prevents duplicate billing. |
| **13** | `invoices` | `id` (BIGINT IDENTITY) | `booking_id` $
ightarrow$ `bookings(id)` | `invoice_number` (UNIQUE), `issue_date`, `due_date`, `total_amount`, `status` (`ISSUED`, `PAID`, `VOID`) | Legal billing artifact automatically generated upon payment verification. |
| **14** | `refunds` | `id` (BIGINT IDENTITY) | `payment_id` $
ightarrow$ `payments(id)`, `booking_id` $
ightarrow$ `bookings(id)`, `customer_id` $
ightarrow$ `users(id)` | `requested_amount`, `approved_amount`, `reason`, `status` (`REQUESTED`, `APPROVED`, `REJECTED`), `refund_confirmation_code` | Approval triggers booking cancellation and automated resource release. |
| **15** | `tickets` | `id` (BIGINT IDENTITY) | `customer_id` $
ightarrow$ `users(id)`, `assigned_to` $
ightarrow$ `users(id)` (NULLable) | `subject`, `category` (`BOOKING`, `PAYMENT`, `GUIDE_QUALITY`, etc.), `priority`, `department`, `status` (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`) | Support ticket entity routing customer inquiries to relevant staff desks. |
| **16** | `ticket_replies` | `id` (BIGINT IDENTITY) | `ticket_id` $
ightarrow$ `tickets(id)`, `replied_by` $
ightarrow$ `users(id)` | `message`, `is_staff_reply` (BIT), `attachments`, `created_at` | Threaded chronological communication history attached to support tickets. |

---

# 4. Domain Architecture & The 6 Functional Modules

## 4.1 Module 1 – Tour & Package Management (Catalog)
* **Module Lead & Owner:** K.J. Jaswinth (IT25100569)
* **Designated Actors:** Tour Operations Manager (`ROLE_TOUR_OPS_MANAGER`), General Manager (`ROLE_GM` / `ROLE_ADMIN`), Customer.
* **Lab 03 Use Cases Covered:**
  * **UC#1:** *Search for Tour Packages, Destinations, Hotels, and Transport* (Priority: 5)
  * **UC#2:** *Add or Update Tour Package* (Priority: 5)
* **Component Architecture:**
  * **Controllers:** `PackageController.java`, `ReviewController.java`
  * **Services:** `PackageService.java`, `ReviewService.java`
  * **Repositories:** `PackageRepository.java`, `ReviewRepository.java`
  * **Entities & DTOs:** `Package.java`, `Review.java`, `PackageFormDTO.java`, `PackageSearchDTO.java`
  * **Enums:** `PackageStatus` (`DRAFT`, `PUBLISHED`, `INACTIVE`), `PackageOrigin` (`BROWSABLE`, `FROM_QUOTATION`)
* **Key Business Rules & Workflows:**
  1. **Package Creation & Multi-part Upload:** Manager uploads package details including multi-day itineraries and media. Images are validated and stored as binary data with MIME types.
  2. **Initial Status Gate:** All standard packages initialize in `DRAFT` status and cannot be viewed or booked by customers until explicitly published.
  3. **GM Publication Sign-Off:** High-value or newly drafted packages require approval sign-off, updating `published_at` and setting status to `PUBLISHED`.
  4. **Multi-Faceted Search Engine:** Dynamic filtering by destination keyword, maximum price ceiling, travel duration, and guest ratings.
  5. **Verified Review Policy:** Reviews are strictly restricted to customers who completed bookings for the specified package.

## 4.2 Module 2 – Booking & Resource Availability (Conflict Engine)
* **Module Lead & Owner:** M.H.M. Basith (IT25100552)
* **Designated Actors:** Tour Operations Manager (`ROLE_TOUR_OPS_MANAGER`), Customer, Travel Consultant.
* **Lab 03 Use Cases Covered:**
  * **UC#3:** *Create Booking for Tour, Hotel, or Transport* (Priority: 5)
  * **UC#4:** *Detect Booking Conflicts and Resolve Resource Assignments* (Priority: 5)
  * **UC#17:** *Add or Update Resource with Cost* (Priority: 5)
* **Component Architecture:**
  * **Controllers:** `TourOpsController.java`, `BookingController.java`
  * **Services:** `ResourceService.java`, `AvailabilityService.java`, `ConflictDetectionService.java`, `BookingService.java`
  * **Repositories:** `ResourceRepository.java`, `ResourceAssignmentRepository.java`, `BookingRepository.java`
  * **Entities & DTOs:** `Resource.java`, `ResourceAssignment.java`, `Booking.java`, `BookingFormDTO.java`
  * **Enums:** `ResourceType` (`VEHICLE`, `GUIDE`, `HOTEL_ROOM`, `ACTIVITY`), `ResourceStatus` (`ACTIVE`, `INACTIVE`), `BookingStatus` (`PENDING_PAYMENT`, `CONFIRMED`, `COMPLETED`, `CANCELLED`)
* **Key Business Rules & Workflows:**
  1. **Resource Registration & Rate Assignment:** Distinct validation logic per resource type (e.g., vehicles require plate numbers and seat capacity; guides require language certifications).
  2. **Mathematical Conflict Detection Algorithm:** The core scheduling engine evaluates temporal intersections:
     $$	ext{Conflict} \iff (	ext{Existing.StartDate} \le 	ext{Requested.EndDate}) \land (	ext{Existing.EndDate} \ge 	ext{Requested.StartDate})$$
     Where `status` is in `('RESERVED', 'CONFIRMED')`.
  3. **Atomic Booking Reservation:** When a booking is submitted, all required package resources are tentatively set to `RESERVED` for the exact date range.
  4. **Automated Conflict Resolution / Fallback:** If a resource collision occurs, `AvailabilityService.findAvailableResourcesByType()` identifies and proposes active, non-overlapping substitutes of identical type and capacity.

## 4.3 Module 3 – Trip Planning & Custom Quotation
* **Module Lead & Owner:** M.K.P.P Ranawake (IT25100561)
* **Designated Actors:** Travel Consultant (`ROLE_TRAVEL_CONSULTANT`), Customer (Tourist).
* **Lab 03 Use Cases Covered:**
  * **UC#5:** *Submit Custom Trip Request and Receive Quotation* (Priority: 4)
  * **UC#6:** *Process Customer Changes to Quotation* (Priority: 4)
  * **UC#7:** *Convert Quotation to Booking* (Priority: 5)
* **Component Architecture:**
  * **Controllers:** `TripRequestController.java`, `ConsultantController.java`
  * **Services:** `TripRequestService.java`, `QuotationService.java`, `SystemConfigService.java`
  * **Repositories:** `TripRequestRepository.java`, `QuotationRepository.java`, `QuotationLineRepository.java`, `SystemConfigRepository.java`
  * **Entities & DTOs:** `TripRequest.java`, `Quotation.java`, `QuotationLine.java`, `QuotationFormDTO.java`, `QuotationLineDTO.java`
  * **Enums:** `TripRequestStatus` (`SUBMITTED`, `QUOTED`, `ACCEPTED`, `CONVERTED_TO_BOOKING`), `QuotationStatus` (`DRAFT`, `SENT`, `APPROVED`, `REJECTED`, `CONVERTED`)
* **Key Business Rules & Workflows:**
  1. **Bespoke Trip Inquiry:** Customers submit requests with specific budgetary constraints, start/end dates, group size, and interests (e.g., "Eco-Tourism & Hiking").
  2. **Quotation Builder Workspace:** Consultant loads the customer request, browses available resources, and selects itemized lines (e.g., 5 days Luxury SUV + 4 nights Hotel Deluxe).
  3. **Dynamic Profit Margin Computation:**
     $$	ext{Base Subtotal} = \sum_{i=1}^{n} (	ext{unit\_cost}_i 	imes 	ext{quantity}_i)$$
     $$	ext{Profit Amount} = 	ext{Base Subtotal} 	imes \left(rac{	ext{Margin Percentage}}{100}
ight)$$
     $$	ext{Total Price} = 	ext{Base Subtotal} + 	ext{Profit Amount}$$
     Margin is dynamically loaded from `system_configs` (`DEFAULT_PROFIT_MARGIN`).
  4. **Customer Approval & Seamless Conversion:** Upon customer acceptance (`APPROVED`), the consultant triggers `convertQuotationToBooking()`, which automatically generates a new private `Package` (`origin = FROM_QUOTATION`) and an active `Booking` (`status = PENDING_PAYMENT`), advancing the quotation to `CONVERTED`.

## 4.4 Module 4 – Payment, Invoicing & Refund Processing
* **Module Lead & Owner:** H.M.M.P Herath (IT25100559)
* **Designated Actors:** Finance & Administration Officer (`ROLE_FINANCE_OFFICER`), Customer, Payment Gateway (External).
* **Lab 03 Use Cases Covered:**
  * **UC#8:** *Process Payment and Generate Invoice* (Priority: 5)
  * **UC#9:** *Process Refund Request* (Priority: 4)
* **Component Architecture:**
  * **Controllers:** `PaymentController.java`
  * **Services:** `PaymentService.java`, `PaymentGatewayService.java`, `InvoiceService.java`, `RefundService.java`
  * **Repositories:** `PaymentRepository.java`, `InvoiceRepository.java`, `RefundRepository.java`
  * **Entities & DTOs:** `Payment.java`, `Invoice.java`, `Refund.java`, `PaymentDTO.java`, `RefundRequestDTO.java`
  * **Enums:** `PaymentStatus` (`PENDING`, `VERIFIED`, `DECLINED`), `InvoiceStatus` (`ISSUED`, `PAID`, `VOID`), `RefundStatus` (`REQUESTED`, `APPROVED`, `REJECTED`)
* **Key Business Rules & Workflows:**
  1. **Gateway Simulation & Idempotency Check:** `PaymentGatewayService` simulates bank card network processing. Test cards ending in `0000` simulate declined transactions. A database check on `transaction_id` enforces idempotent processing.
  2. **Dual-Trigger on Verification:** When payment is verified:
     - Booking status is updated from `PENDING_PAYMENT` to `CONFIRMED`.
     - `InvoiceService` generates an official legal tax invoice (`INV-YYYY-XXXX`) with status `PAID`.
     - Associated `ResourceAssignment` entries advance from `RESERVED` to `CONFIRMED`.
  3. **Refund Request Life Cycle:** Customers can request refunds on confirmed bookings. The Finance Officer evaluates the request reason.
  4. **Automated Resource Deallocation on Refund:** When a refund is approved (`APPROVED`), the system generates an audit code (`REF-XXXX`), automatically cancels the booking (`CANCELLED`), and cascades status `RELEASED` to all held resources, freeing company assets.

## 4.5 Module 5 – Customer Communication & Support (Tickets)
* **Module Lead & Owner:** S.M.L.M.B Senanayake (IT25100585)
* **Designated Actors:** Customer Relations Officer (`ROLE_CUSTOMER_RELATIONS_OFFICER`), Customer (Tourist), Department Staff.
* **Lab 03 Use Cases Covered:**
  * **UC#10:** *Submit Inquiry, Complaint, or Review* (Priority: 4)
  * **UC#11:** *Track Inquiry/Complaint Status* (Priority: 4)
* **Component Architecture:**
  * **Controllers:** `TicketController.java`, `SupportStaffController.java`
  * **Services:** `TicketService.java`, `TicketRoutingService.java`
  * **Repositories:** `TicketRepository.java`, `TicketReplyRepository.java`
  * **Entities & DTOs:** `Ticket.java`, `TicketReply.java`, `TicketFormDTO.java`, `TicketReplyDTO.java`
  * **Enums:** `TicketCategory` (`BOOKING`, `PAYMENT`, `GUIDE_QUALITY`, `ACCOMMODATION`, `TRANSPORT`, `GENERAL`), `TicketPriority` (`LOW`, `MEDIUM`, `HIGH`), `TicketDepartment` (`FINANCE`, `TOUR_OPS`, `TOUR_CONSULTANT`, `GENERAL`), `TicketStatus` (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`)
* **Key Business Rules & Workflows:**
  1. **Intelligent Ticket Routing:** When a ticket is submitted, `TicketRoutingService` analyzes category and inquiry type to route the ticket to the appropriate department:
     - `PAYMENT` $
ightarrow$ `DEPARTMENT_FINANCE` (Priority: `HIGH`)
     - `GUIDE_QUALITY` / `TRANSPORT` $
ightarrow$ `DEPARTMENT_TOUR_OPS` (Priority: `MEDIUM`)
     - `BOOKING` $
ightarrow$ `DEPARTMENT_TOUR_CONSULTANT` (Priority: `MEDIUM`)
  2. **Threaded Discussion Timeline:** Both customers and staff post replies to tickets. When staff post a reply to an `OPEN` ticket, status automatically transitions to `IN_PROGRESS`.
  3. **Resolution & Closure Protocol:** Staff mark tickets as `RESOLVED`. Customers can verify and transition tickets to `CLOSED`, or tickets auto-close after inactivity. Closed tickets are immutable.

## 4.6 Module 6 – User, Staff & Account Management (Security & Audit)
* **Module Lead & Owner:** H.M.T.D Herath (IT25100644)
* **Designated Actors:** IT Systems Officer (`ROLE_IT_SYSTEMS_OFFICER`), Administrator (`ROLE_ADMIN`), General Manager, All Users.
* **Lab 03 Use Cases Covered:**
  * **UC#12:** *Customer Registration and Account Creation* (Priority: 5)
  * **UC#13:** *User Login with Role-Based Access Control* (Priority: 5)
  * **UC#14:** *Reset Forgotten Password* (Priority: 5)
  * **UC#15:** *Create Staff Account with Role and Permissions Assignment* (Priority: 5)
  * **UC#16:** *Deactivate or Update Staff Account and Permissions* (Priority: 4)
  * **UC#18:** *Configure Global Profit Margin* (Priority: 4)
* **Component Architecture:**
  * **Controllers:** `AccountController.java`, `AdminController.java`, `AuthController.java`
  * **Services:** `UserService.java`, `AuthService.java`, `AuditService.java`, `PermissionService.java`, `CustomUserDetailsService.java`
  * **Repositories:** `UserRepository.java`, `UserActionRepository.java`
  * **Entities & DTOs:** `User.java`, `UserAction.java`, `RegisterDTO.java`, `StaffUserDTO.java`, `PasswordChangeDTO.java`
  * **Enums:** `UserRole` (`ROLE_CUSTOMER`, `ROLE_TOUR_OPS_MANAGER`, `ROLE_TRAVEL_CONSULTANT`, `ROLE_FINANCE_OFFICER`, `ROLE_CUSTOMER_RELATIONS_OFFICER`, `ROLE_IT_SYSTEMS_OFFICER`), `UserStatus` (`ACTIVE`, `DEACTIVATED`)
* **Key Business Rules & Workflows:**
  1. **Public Self-Registration:** Customers register with email uniqueness checks and strict password complexity rules.
  2. **Staff Provisioning Desk:** IT Systems Officer provisions internal staff accounts with explicit role assignment.
  3. **Cryptographic Standards:** Passwords hashed with BCrypt (strength factor: 10). Plaintext passwords are never logged or stored.
  4. **Password Policy Enforcement:** Regex validation requiring at least 8 characters, 1 uppercase letter, 1 digit, and 1 special symbol.
  5. **Account Suspension & Lockout:** Accounts track failed login attempts; accounts lock temporarily after consecutive failures. Deactivated accounts are blocked at authentication.
  6. **Immutable Security Audit Log:** Critical actions (staff creation, role changes, package publishing, refund decisions) trigger `AuditService.logAction()`, recording `user_id`, `action`, `delta`, `timestamp`, and `ip_address`.

---

# 5. Cross-Cutting Concerns & Technical Architecture

## 5.1 Security Architecture & URL Authorization Mapping
Spring Security 6 enforces declarative role-based authorization:

```java
// SecurityConfig.java snippet representing authorization matrix
http
    .authorizeHttpRequests(auth -> auth
        // Public Access
        .requestMatchers("/", "/home", "/about", "/contact", "/catalog/**", "/auth/**", "/css/**", "/js/**", "/images/**").permitAll()
        // Customer Operations
        .requestMatchers("/customer/**").hasRole("CUSTOMER")
        // Tour Operations Manager
        .requestMatchers("/staff/tour-ops/**").hasAnyRole("TOUR_OPS_MANAGER", "ADMIN")
        // Travel Consultant
        .requestMatchers("/staff/consultant/**").hasAnyRole("TRAVEL_CONSULTANT", "ADMIN")
        // Finance Officer
        .requestMatchers("/staff/finance/**").hasAnyRole("FINANCE_OFFICER", "ADMIN")
        // Customer Relations Officer
        .requestMatchers("/staff/support/**").hasAnyRole("CUSTOMER_RELATIONS_OFFICER", "ADMIN")
        // IT Systems Officer & System Administration
        .requestMatchers("/admin/**", "/system/**").hasAnyRole("IT_SYSTEMS_OFFICER", "ADMIN")
        .anyRequest().authenticated()
    )
    .formLogin(login -> login
        .loginPage("/auth/login")
        .successHandler(customAuthenticationSuccessHandler)
        .failureHandler(customAuthenticationFailureHandler)
        .permitAll()
    )
    .logout(logout -> logout
        .logoutUrl("/auth/logout")
        .logoutSuccessUrl("/auth/login?logout=true")
        .invalidateHttpSession(true)
        .deleteCookies("JSESSIONID")
    );
```

## 5.2 Global Exception Handling & Resilience Strategy
A centralized `@ControllerAdvice` (`GlobalExceptionHandler.java`) catches and maps domain exceptions to user-friendly error views:

| Domain Exception | Root Cause Condition | HTTP Status / View Outcome | User Message / Action |
| :--- | :--- | :--- | :--- |
| `ResourceConflictException` | Overlapping date allocation on vehicle, guide, or room. | `409 Conflict` $
ightarrow$ `error/conflict.html` | Displays conflicting resource name and alternative available resources. |
| `DuplicatePaymentException` | Idempotency collision on `transaction_id`. | `400 Bad Request` $
ightarrow$ `error/payment-error.html` | "This transaction has already been processed. Double charge prevented." |
| `ResourceNotFoundException` | Entity ID does not exist in database. | `404 Not Found` $
ightarrow$ `error/404.html` | "The requested tour package or booking could not be located." |
| `UnauthorizedException` | Access attempt across tenant / customer boundaries. | `403 Forbidden` $
ightarrow$ `error/403.html` | "You do not have permission to view or modify this record." |
| `ValidationException` | Programmatic business constraint violation. | `422 Unprocessable Entity` $
ightarrow$ Previous Form | Form re-rendered with specific field validation error indicators. |

## 5.3 Audit Logging & Non-Repudiation Architecture
`AuditService.java` provides compliance logging:
* **Trigger Events:** Staff user provisioning, role elevation, password modifications, package status changes, quotation generation, payment confirmations, refund approvals, and ticket resolutions.
* **Storage:** Immutable records in `user_actions` with foreign key linking to `users.id`, user email, action name, before/after delta text, IP address, and server timestamp (`GETDATE()`).

---

# 6. Step-by-Step Implementation Roadmap (WBS)

The implementation plan is structured into 9 chronological phases:

```
[Phase 1] Project Setup & Base Architecture (Days 1-4)
    │
    ▼
[Phase 2] Security, RBAC & User Management (Days 5-8)
    │
    ▼
[Phase 3] Tour Catalog & Resource Inventory (Days 9-14)
    │
    ▼
[Phase 4] Conflict Engine & Booking Management (Days 15-20)
    │
    ▼
[Phase 5] Custom Trip Planning & Dynamic Quotations (Days 21-26)
    │
    ▼
[Phase 6] Payment Gateway Simulation, Invoicing & Refunds (Days 27-32)
    │
    ▼
[Phase 7] Support Ticketing & Routing Engine (Days 33-36)
    │
    ▼
[Phase 8] Comprehensive Verification & Testing (Days 37-41)
    │
    ▼
[Phase 9] Deployment, Performance Tuning & Handover (Days 42-45)
```

### **Phase 1: Project Setup, Tooling & Database Foundation (Days 1–4)**
* **Deliverables:** Maven project structure, Spring Boot 3.3.3 initialization, embedded Tomcat 10, database connection pools, Git repository with branching model.
* **Key Tasks:**
  1. Configure `pom.xml` with dependencies: Web, Security, Data JPA, Thymeleaf, Validation, MSSQL driver, H2, Test.
  2. Implement `application.yml` profile configuration for MSSQL (`2026-SKU-08`) and in-memory H2 fallback.
  3. Execute `schema-mssql.sql` establishing all 16 database tables, constraints, and clustered indices.
  4. Implement `BaseEntity.java` providing common audited timestamps (`createdAt`, `updatedAt`).

### **Phase 2: Security Framework, RBAC & Account Management (Days 5–8)**
* **Deliverables:** Authentication engine, role-based filter chains, password hashing, user registration, and admin provisioning desk.
* **Key Tasks:**
  1. Implement `User.java`, `UserRole.java`, `UserStatus.java`, and `UserRepository.java`.
  2. Configure `SecurityConfig.java` with BCrypt password encoder (`PasswordConfig.java`).
  3. Implement `CustomUserDetailsService.java` loading authorities dynamically from database.
  4. Create `CustomAuthenticationSuccessHandler.java` redirecting actors to their dedicated portals:
     - `ROLE_CUSTOMER` $
ightarrow$ `/customer/dashboard`
     - `ROLE_TOUR_OPS_MANAGER` $
ightarrow$ `/staff/tour-ops/dashboard`
     - `ROLE_TRAVEL_CONSULTANT` $
ightarrow$ `/staff/consultant/dashboard`
     - `ROLE_FINANCE_OFFICER` $
ightarrow$ `/staff/finance/dashboard`
     - `ROLE_CUSTOMER_RELATIONS_OFFICER` $
ightarrow$ `/staff/support/dashboard`
     - `ROLE_IT_SYSTEMS_OFFICER` $
ightarrow$ `/admin/dashboard`
  5. Build `AuthController.java`, `AdminController.java`, `AccountController.java`.
  6. Implement `AuditService.java` and `UserActionRepository.java`.

### **Phase 3: Tour Catalog & Resource Inventory (Days 9–14)**
* **Deliverables:** Package creation, media upload handler, draft/publish lifecycle, public search engine, resource registration.
* **Key Tasks:**
  1. Implement `Package.java`, `PackageStatus.java`, `PackageOrigin.java`, `PackageRepository.java`.
  2. Develop `PackageService.java` with draft saving, image-to-byte conversion (`ImageUploadUtil.java`), and validation.
  3. Build `PackageController.java` with `/staff/tour-ops/package/new`, `/catalog/packages`, and `/catalog/package/{id}`.
  4. Implement `Resource.java`, `ResourceType.java`, `ResourceStatus.java`, `ResourceRepository.java`.
  5. Build resource management views (`resource-form.html`, `resources.html`).
  6. Implement verified reviews system (`Review.java`, `ReviewRepository.java`, `ReviewController.java`).

### **Phase 4: Conflict Engine & Booking Management (Days 15–20)**
* **Deliverables:** Scheduling engine, conflict detection algorithms, booking placement, and resource assignment lifecycle.
* **Key Tasks:**
  1. Implement `ResourceAssignment.java` and `ResourceAssignmentRepository.java`.
  2. Engineer `ConflictDetectionService.java` executing range overlap queries:
     `WHERE resource_id = :id AND status IN ('RESERVED', 'CONFIRMED') AND (startDate <= :end AND endDate >= :start)`.
  3. Implement `AvailabilityService.java` managing `reserveResource()`, `releaseAssignmentsForBooking()`, and substitute discovery.
  4. Build `Booking.java`, `BookingStatus.java`, `BookingRepository.java`, and `BookingService.java`.
  5. Build customer booking flow (`booking-form.html`, `booking-confirmation.html`, `my-bookings.html`).

### **Phase 5: Custom Trip Planning & Dynamic Quotations (Days 21–26)**
* **Deliverables:** Custom trip inquiry form, consultant quotation builder, dynamic profit margin engine, quotation conversion to active bookings.
* **Key Tasks:**
  1. Implement `TripRequest.java`, `TripRequestStatus.java`, `TripRequestRepository.java`, and `TripRequestService.java`.
  2. Implement `SystemConfig.java` and `SystemConfigService.java` providing dynamic profit margin retrieval.
  3. Build `Quotation.java`, `QuotationLine.java`, `QuotationRepository.java`, and `QuotationService.java`.
  4. Develop mathematical subtotal and margin calculation utilities (`CostCalculationUtil.java`).
  5. Build consultant workspace (`quotation-builder.html`) and customer review interface (`quotation-detail.html`).
  6. Implement atomic conversion method: `convertQuotationToBooking()`.

### **Phase 6: Payment Simulation, Invoicing & Refunds (Days 27–32)**
* **Deliverables:** Bank payment simulation, idempotency guard, automated invoice generation, customer refund desk, and Finance Officer approval workflow.
* **Key Tasks:**
  1. Implement `Payment.java`, `PaymentStatus.java`, `PaymentMethod.java`, `PaymentRepository.java`.
  2. Implement `PaymentGatewayService.java` with test card verification and transaction reference generation (`TXN-timestamp-uuid`).
  3. Implement `PaymentService.java` with duplicate transaction check and booking confirmation trigger.
  4. Build `Invoice.java`, `InvoiceStatus.java`, `InvoiceRepository.java`, and `InvoiceService.java` producing formatted invoices (`INV-YYYY-XXXX`).
  5. Build `Refund.java`, `RefundStatus.java`, `RefundRepository.java`, and `RefundService.java`.
  6. Connect refund approval to automatic booking cancellation and resource release.

### **Phase 7: Customer Communication & Support Ticketing (Days 33–36)**
* **Deliverables:** Multi-category support ticket submission, rule-based department routing, SLA prioritization, CRO response desk, and ticket timeline.
* **Key Tasks:**
  1. Implement `Ticket.java`, `TicketReply.java`, `TicketCategory.java`, `TicketPriority.java`, `TicketDepartment.java`, `TicketStatus.java`.
  2. Implement `TicketRoutingService.java` applying automated semantic routing rules.
  3. Implement `TicketService.java` handling ticket creation, reply appending, and status progression (`OPEN` $
ightarrow$ `IN_PROGRESS` $
ightarrow$ `RESOLVED` $
ightarrow$ `CLOSED`).
  4. Build customer support portal (`submit-ticket.html`, `customer-tickets.html`, `customer-ticket-detail.html`).
  5. Build staff support console (`support-staff-tickets.html`).

### **Phase 8: Comprehensive Verification & Testing (Days 37–41)**
* **Deliverables:** Automated unit test suite, repository integration tests, web slice MVC tests, and end-to-end verification against the 6 UML Sequence Diagrams.
* **Key Tasks:**
  1. Author unit tests covering `ConflictDetectionServiceTest`, `CostCalculationUtilTest`, `AuthServiceTest`.
  2. Author repository tests with H2 database (`@DataJpaTest`).
  3. Execute role security verification tests (`@WebMvcTest` with `@WithMockUser`).
  4. Validate all 141 steps in `sequence-diagram-full-flow.md`.

### **Phase 9: Deployment, Performance Tuning & Handover (Days 42–45)**
* **Deliverables:** Production MSSQL database setup, data seeding via `DataInitializer.java`, documentation packaging, and final demonstration walkthrough.
* **Key Tasks:**
  1. Seed default accounts (Admin, Tour Ops Manager, Consultant, Finance Officer, CRO, Customer) via `DataInitializer.java`.
  2. Configure connection pooling, Hibernate batch size (`hibernate.jdbc.batch_size=10`), and format SQL properties.
  3. Generate production deployment package (`mvn clean package`).
  4. Verify system documentation: EER diagrams, Sequence diagrams, Full flow specification, and Implementation plan.

---

# 7. Verification, Quality Assurance & Test Strategy

## 7.1 Testing Pyramid Breakdown

```
        /        /   \        E2E Acceptance Tests (Selenium / Manual Scenario Verification)
      /=====\       Coverage: 6 Master UML Sequence Scenarios & CRUD flows
     /           /         \     Integration & Slice Tests (Spring Boot Test, WebMvcTest, DataJpaTest)
   /===========\    Coverage: Security Filters, Repositories, Database Constraints
  /              /               \  Unit Tests (JUnit 5, Mockito)
/=================\ Coverage: Calculation Utils, Conflict Engine, Password Validation
```

## 7.2 Automated Test Matrix by Module

| Test Category | Target Component | Test Scenario / Assertion | Expected Outcome |
| :--- | :--- | :--- | :--- |
| **Unit Test** | `ConflictDetectionService` | Query overlapping date ranges (`2026-10-01` to `2026-10-05` vs existing `2026-10-03` to `2026-10-07`). | Returns `true` (Conflict detected). |
| **Unit Test** | `CostCalculationUtil` | Base subtotal: 100,000.00; Profit margin: 15.00%. | Total: 115,000.00 exact calculation. |
| **Unit Test** | `AuthService` | Password complexity: "weakpass" vs "Island@2026". | "weakpass" $
ightarrow$ `false`; "Island@2026" $
ightarrow$ `true`. |
| **Slice Test** | `SecurityConfig` | Anonymous request to `/customer/booking/create`. | HTTP 302 Redirect to `/auth/login`. |
| **Slice Test** | `SecurityConfig` | Customer (`ROLE_CUSTOMER`) accessing `/admin/users`. | HTTP 403 Forbidden. |
| **Integration Test** | `PaymentRepository` | Inserting duplicate `transaction_id` on payments table. | Throws `DataIntegrityViolationException` (Unique constraint). |
| **Integration Test** | `RefundService` | Approving refund for booking with active vehicle assignment. | Booking status $
ightarrow$ `CANCELLED`; Assignment $
ightarrow$ `RELEASED`. |
| **Integration Test** | `TicketRoutingService` | Submitting ticket with category `PAYMENT`. | Routed to `DEPARTMENT_FINANCE` with priority `HIGH`. |

## 7.3 Traceability to UML Sequence Diagrams
The implementation plan directly corresponds to the 6 editable UML sequence diagrams generated in `docs/sequence-diagrams/Island-Trails-Lanka-Sequence-Diagrams.drawio`:
* **Diagram 1 $
ightarrow$ Module 1:** Tour Package creation, validation, and publication workflow.
* **Diagram 2 $
ightarrow$ Module 2:** Resource creation, booking placement, and conflict resolution.
* **Diagram 3 $
ightarrow$ Module 3:** Custom trip inquiry, quotation builder, and booking conversion.
* **Diagram 4 $
ightarrow$ Module 4:** Payment authorization, invoice generation, and refund processing.
* **Diagram 5 $
ightarrow$ Module 5:** Support ticket submission, department routing, and threaded response.
* **Diagram 6 $
ightarrow$ Module 6:** Customer self-registration, admin staff provisioning, and audit logging.

---

# 8. Deployment, Environment & Operational Runbook

## 8.1 System Prerequisites
* **Operating System:** Windows 10/11, Linux (Ubuntu 22.04 LTS), or macOS.
* **Java Runtime:** Eclipse Temurin / OpenJDK 17 (64-bit).
* **Database Engine:** Microsoft SQL Server 2019/2022 Express / Developer Edition.
* **Build System:** Apache Maven 3.9+.

## 8.2 Database Provisioning Steps (MSSQL)
1. Launch SQL Server Management Studio (SSMS) and connect to the local instance (`localhost:1433`).
2. Execute the database initialization DDL script:
   ```powershell
   sqlcmd -S localhost -U sa -P IT25100552 -i src/main/resources/schema-mssql.sql
   ```
3. Verify that database `islandtrails` (or `2026-SKU-08`) is created with all 16 tables.

## 8.3 Application Build & Execution
* **Run in Development with MSSQL Profile:**
  ```powershell
  mvn spring-boot:run -Dspring-boot.run.profiles=mssql
  ```
* **Run Automated Test Suite (H2 in-memory):**
  ```powershell
  mvn clean test
  ```
* **Production Packaging:**
  ```powershell
  mvn clean package -DskipTests
  java -jar target/island-trails-system-1.0.0.jar --spring.profiles.active=mssql
  ```

## 8.4 Default Provisioned Demonstration Credentials
Upon first application startup, `DataInitializer.java` seeds baseline demonstration accounts:

| Portal / Role | Email Address | Password | Initial Dashboard Access |
| :--- | :--- | :--- | :--- |
| **System Administrator** | `admin@islandtrails.lk` | `Admin@123` | `/admin/dashboard` |
| **IT Systems Officer** | `it@islandtrails.lk` | `Staff@123` | `/admin/users` |
| **Tour Operations Manager** | `tourops@islandtrails.lk` | `Staff@123` | `/staff/tour-ops/dashboard` |
| **Travel Consultant** | `consultant@islandtrails.lk` | `Staff@123` | `/staff/consultant/dashboard` |
| **Finance Officer** | `finance@islandtrails.lk` | `Staff@123` | `/staff/finance/dashboard` |
| **Customer Relations Officer** | `support@islandtrails.lk` | `Staff@123` | `/staff/support/dashboard` |
| **Customer (Demo)** | `customer@islandtrails.lk` | `Customer@123` | `/catalog/packages` |

---

# 9. Conclusion & Document Sign-Off
This Implementation Plan provides an authoritative, complete, and reproducible blueprint for the Island Trails Lanka Web-Based Tour and Tourism Management System. By adhering to strict BCE layering, Spring Security 6 RBAC, 3NF database normalization, and automated conflict detection, the resulting system satisfies all SE2030 software engineering curriculum requirements and enterprise operational standards.
