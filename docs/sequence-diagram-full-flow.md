# Sequence Diagram Full Flow Specification
**Project:** Island Trails Lanka (Pvt) Ltd – Web-Based Tour and Tourism Management System
**Course:** Software Engineering | SE2030 / IT2030
**Artifact:** Complete Textual Sequence Flow Specification

---

# Module 1 – Tour & Package Management

## Use Case UC#2 – Add / Update Tour Package

### Main Success Flow

1. **Tour Operations Manager → packageForm (package-form.html) :** `navigate(/staff/tour-ops/package/new)`
   * **Purpose:** The Tour Operations Manager accesses the package creation and resource assignment interface.
   * **Data/parameters:** HTTP GET request, authenticated session credentials (`ROLE_TOUR_OPS_MANAGER` or `ROLE_ADMIN`).

2. **packageForm (package-form.html) → Tour Operations Manager :** `displayPackageForm()`
   * **Purpose:** Renders the form view allowing input of tour details, pricing, duration, media attachments, and resource assignments.
   * **Data/parameters:** HTML form containing inputs for `name`, `destination`, `basePrice`, `durationDays`, `description`, `imageFile`, and selectable resource multi-select checkboxes.

3. **Tour Operations Manager → packageForm (package-form.html) :** `enterPackageDetails(name, destination, price, durationDays, description, imageFile, resourceIds)`
   * **Purpose:** The manager fills in all mandatory package attributes and selects required resources (vehicles, drivers, tour guides, hotel allocations).
   * **Data/parameters:** `name: String`, `destination: String`, `basePrice: BigDecimal`, `durationDays: Integer`, `description: String`, `imageFile: MultipartFile`, `resourceIds: List<Long>`.

4. **packageForm (package-form.html) → PackageController :** `POST /staff/tour-ops/package/new createPackage(packageDTO)`
   * **Purpose:** Submits the form data encapsulated as a Data Transfer Object to the server-side controller.
   * **Data/parameters:** `packageDTO: PackageFormDTO` containing all submitted form fields and bound validation attributes.

5. **PackageController → PackageController :** `validate(name, basePrice, durationDays)`
   * **Purpose:** Executes server-side input validation and checks `@Valid` binding constraints.
   * **Data/parameters:** `name != null && !name.isBlank()`, `basePrice != null && basePrice > 0`, `durationDays != null && durationDays > 0`.

6. **Loop [for each resourceId in packageDTO.resourceIds]**
   * **PackageController → ConflictDetectionService :** `hasConflict(resourceId, startDate, endDate)`
     * **Purpose:** Checks if each assigned resource is available during the tentative operational schedule or overlapping bookings.
     * **Data/parameters:** `resourceId: Long`, `startDate: LocalDate`, `endDate: LocalDate`.
   * **ConflictDetectionService → Database (ResourceAssignmentRepository) :** `findOverlapping(resourceId, startDate, endDate)`
     * **Purpose:** Executes SQL/JPQL query to find any conflicting assignments in `RESERVED` or `CONFIRMED` state.
     * **Data/parameters:** `SELECT ra FROM ResourceAssignment ra WHERE ra.resource.id = :resourceId AND ra.status IN ('RESERVED', 'CONFIRMED') AND (ra.startDate <= :endDate AND ra.endDate >= :startDate)`.
   * **Database (ResourceAssignmentRepository) → ConflictDetectionService :** `emptyList`
     * **Purpose:** Confirms no overlapping bookings exist for the given resource.
     * **Data/parameters:** `List<ResourceAssignment>` (empty).
   * **ConflictDetectionService → PackageController :** `false`
     * **Purpose:** Returns boolean indicator confirming no scheduling conflict exists for the resource.
     * **Data/parameters:** `boolean: false`.

7. **PackageController → PackageService :** `createPackage(name, destination, description, basePrice, durationDays, imageData, imageMimeType, origin, createdBy, DRAFT)`
   * **Purpose:** Invokes service business logic to assemble and persist the new tour package.
   * **Data/parameters:** Package attributes, byte array of image (`ImageUploadUtil.toByteArray(imageFile)`), `origin: PackageOrigin.STANDARD`, `createdBy: Long (managerId)`, initial status `PackageStatus.DRAFT`.

8. **PackageService → Package :** `new Package(...)`
   * **Purpose:** Instantiates the domain entity and initializes audit timestamps and default properties.
   * **Data/parameters:** Entity constructor attributes.

9. **Package → PackageService :** `pkg`
   * **Purpose:** Returns the instantiated domain model instance.
   * **Data/parameters:** Unpersisted `Package` entity instance.

10. **PackageService → Database (PackageRepository) :** `save(pkg)`
    * **Purpose:** Persists the new package record to the database table `packages`.
    * **Data/parameters:** `INSERT INTO packages (name, destination, description, base_price, duration_days, image_data, image_mime_type, status, origin, created_by, created_at, updated_at) VALUES (...)`.

11. **Database (PackageRepository) → PackageService :** `savedPkg`
    * **Purpose:** Returns the persisted package entity populated with auto-generated primary key `id`.
    * **Data/parameters:** `savedPkg: Package` (`id: Long`, `status: DRAFT`).

12. **PackageService → PackageController :** `savedPkg`
    * **Purpose:** Returns the created package entity to the controller.
    * **Data/parameters:** `savedPkg: Package (status=DRAFT)`.

13. **Loop [for each resourceId in packageDTO.resourceIds]**
    * **PackageController → ConflictDetectionService / AvailabilityService :** `reserveResource(resourceId, packageId, null, startDate, endDate)`
      * **Purpose:** Links and reserves the selected resources for the package lifecycle.
      * **Data/parameters:** `resourceId: Long`, `packageId: Long`, `bookingId: null`, `startDate: LocalDate`, `endDate: LocalDate`.
    * **AvailabilityService → Database (ResourceAssignmentRepository) :** `save(resourceAssignment)`
      * **Purpose:** Inserts resource assignment record with status `RESERVED`.
      * **Data/parameters:** `INSERT INTO resource_assignments (resource_id, package_id, status, start_date, end_date) VALUES (..., 'RESERVED', ...)`.
    * **Database (ResourceAssignmentRepository) → AvailabilityService :** `savedAssignment`
      * **Purpose:** Returns the persisted resource assignment entity.
      * **Data/parameters:** `ResourceAssignment` instance (`status=RESERVED`).
    * **AvailabilityService → PackageController :** `ResourceAssignment (RESERVED)`
      * **Purpose:** Confirms successful resource reservation.

14. **Tour Operations Manager → PackageController :** `updatePackageStatus(id, PUBLISHED)`
    * **Purpose:** Initiates status transition to make the package publicly visible and bookable.
    * **Data/parameters:** `packageId: Long`, `newStatus: PackageStatus.PUBLISHED`.

15. **Optional Flow [General Manager Approval Required]**
    * **PackageController → General Manager :** `notifyApprovalRequired(packageId)`
      * **Purpose:** Sends notification/alert to General Manager for package publication approval.
      * **Data/parameters:** `packageId: Long`, summary of pricing and itinerary.
    * **General Manager → PackageController / PackageService :** `approvePackage(packageId)`
      * **Purpose:** General Manager reviews package content, pricing margins, and signs off on publication.
      * **Data/parameters:** `packageId: Long`, `decision: APPROVED`.
    * **PackageService → Database (PackageRepository) :** `updateStatus(id, PUBLISHED)`
      * **Purpose:** Updates package status and records publication timestamp.
      * **Data/parameters:** `UPDATE packages SET status = 'PUBLISHED', published_at = GETDATE(), updated_at = GETDATE() WHERE id = :packageId`.
    * **Database (PackageRepository) → PackageService :** `rowsUpdated: 1`
      * **Purpose:** Confirms successful database update.
    * **PackageService → General Manager :** `package published successfully`
      * **Purpose:** Confirms publication to General Manager.

### Alternative / Exception Flows

#### Alternative Flow A – Form Validation Failure

1. **PackageController → PackageController :** `validate(...)` fails due to blank name, non-positive price (`basePrice <= 0`), negative duration, or missing required media.
2. **PackageController → packageForm (package-form.html) :** `return "catalog/package-form"`
   * **Purpose:** Re-renders the form with validation error messages and previous user input preserved via `BindingResult`.
   * **Data/parameters:** Model containing `packageDTO` and `org.springframework.validation.BindingResult` error map.
3. **packageForm (package-form.html) → Tour Operations Manager :** `displayFormWithErrors()`
   * **Purpose:** Displays field-level error messages (e.g., "Base price must be greater than 0").

#### Alternative Flow B – Resource Conflict Detected During Package Creation

1. **PackageController → ConflictDetectionService :** `hasConflict(resourceId, startDate, endDate)`
2. **ConflictDetectionService → Database (ResourceAssignmentRepository) :** `findOverlapping(...)`
3. **Database (ResourceAssignmentRepository) → ConflictDetectionService :** `List<ResourceAssignment> (non-empty)`
4. **ConflictDetectionService → PackageController :** `true` (conflict exists)
5. **PackageController → packageForm (package-form.html) :** `return "catalog/package-form"` with error message
   * **Purpose:** Halts package creation; does not persist package or assign conflicting resource.
   * **Data/parameters:** Model attribute `errorMessage: "Selected resource [Name] has an overlapping assignment for the specified period"`.
6. **packageForm (package-form.html) → Tour Operations Manager :** `displayConflictAlert()`
   * **Purpose:** Informs the manager of the exact resource scheduling conflict so alternative resources can be chosen.

### Return Flow

1. **PackageController → packageForm (package-form.html) :** `redirect:/staff/tour-ops/packages` with `FlashAttributes("successMessage", "Package created successfully")`
   * **Purpose:** Issues HTTP 302 Redirect to package management inventory listing page following Post/Redirect/Get pattern.
2. **packageForm (package-form.html) → Tour Operations Manager :** `displayPackageCatalog()`
   * **Purpose:** Displays updated package list showing newly added package in `DRAFT` or `PUBLISHED` state.


---

# Module 2 – Booking & Resource Availability

## Use Case UC#17 – Add / Update Resource with Cost

### Main Success Flow

1. **Tour Operations Manager → resourceForm (resource-form.html) :** `navigate(/staff/tour-ops/resource/new)`
   * **Purpose:** Tour Operations Manager accesses resource creation form.
   * **Data/parameters:** HTTP GET request.

2. **resourceForm (resource-form.html) → Tour Operations Manager :** `displayResourceForm()`
   * **Purpose:** Renders the form inputs for resource registration.
   * **Data/parameters:** Form inputs for `resourceType` (`VEHICLE`, `DRIVER`, `TOUR_GUIDE`, `HOTEL_ROOM`), `name`, `unitCost`, `contactNumber`, `plateNumber`, `seatCapacity`.

3. **Tour Operations Manager → resourceForm (resource-form.html) :** `enterResourceDetails(resourceType, name, unitCost, plateNumber, seatCapacity, ...)`
   * **Purpose:** Manager fills in the resource profile and cost per unit/day.
   * **Data/parameters:** `resourceType: ResourceType`, `name: String`, `unitCost: BigDecimal`, `plateNumber: String`, `seatCapacity: Integer`.

4. **resourceForm (resource-form.html) → TourOpsController :** `POST /staff/tour-ops/resource/new createResource(resource)`
   * **Purpose:** Submits resource payload to controller.
   * **Data/parameters:** Form data bound to `Resource` entity object.

5. **TourOpsController → ResourceService :** `createResource(resource)`
   * **Purpose:** Delegating creation and business validation to the service layer.
   * **Data/parameters:** `resource: Resource`.

6. **ResourceService → ResourceService :** `validate(name, unitCost, type)`
   * **Purpose:** Asserts name is not blank, unit cost is non-negative (`unitCost >= 0`), and resource type is valid.
   * **Data/parameters:** `resource.getName()`, `resource.getUnitCost()`, `resource.getResourceType()`.

7. **ResourceService → Database (ResourceRepository) :** `save(resource)`
   * **Purpose:** Persists the new resource record into database table `resources` with initial status `ACTIVE`.
   * **Data/parameters:** `INSERT INTO resources (name, resource_type, unit_cost, status, plate_number, seat_capacity, created_at, updated_at) VALUES (..., 'ACTIVE', ...)`.

8. **Database (ResourceRepository) → ResourceService :** `savedResource`
   * **Purpose:** Returns saved resource entity with generated ID.
   * **Data/parameters:** `Resource` instance (`id: Long`, `status: ACTIVE`).

9. **ResourceService → TourOpsController :** `savedResource`
   * **Purpose:** Returns persisted entity confirming creation.
   * **Data/parameters:** `Resource` entity.

### Alternative / Exception Flows

#### Alternative Flow A – Invalid Resource Data (ValidationException)

1. **ResourceService → ResourceService :** `validate(...)` fails (e.g., `unitCost < 0` or blank name).
2. **ResourceService → TourOpsController :** `throw ValidationException("Resource name cannot be blank and unit cost must be non-negative")`
3. **TourOpsController → resourceForm (resource-form.html) :** `return "resource/resource-form"` with error model
4. **resourceForm (resource-form.html) → Tour Operations Manager :** `displayValidationError()`

### Return Flow

1. **TourOpsController → Tour Operations Manager :** `redirect:/staff/tour-ops/resources` with `FlashAttribute("successMessage", "Resource added successfully")`
2. **Tour Operations Manager :** Views updated inventory table of operational resources.

---

## Use Case UC#4 – Detect Booking Conflicts and Resolve Resource Assignments

### Main Success Flow

1. **Actor / Customer / Manager → TourOpsController / BookingController :** `createBooking(customerId, packageId, startDate, endDate, travelers)`
   * **Purpose:** Initiates a booking creation requiring resource availability verification.
   * **Data/parameters:** `customerId: Long`, `packageId: Long`, `startDate: LocalDate`, `endDate: LocalDate`, `travelers: Integer`.

2. **TourOpsController → Database (ResourceAssignmentRepository) :** `findByPackageId(packageId)`
   * **Purpose:** Retrieves all baseline resource requirements configured for the selected package.
   * **Data/parameters:** `SELECT ra FROM ResourceAssignment ra WHERE ra.packageEntity.id = :packageId`.

3. **Database (ResourceAssignmentRepository) → TourOpsController :** `List<ResourceAssignment>`
   * **Purpose:** Returns list of required resource assignments.
   * **Data/parameters:** List of `ResourceAssignment` templates associated with the package.

4. **Loop [for each ResourceAssignment ra in packageAssignments]**
   * **TourOpsController → ConflictDetectionService :** `hasConflict(ra.resourceId, startDate, endDate)`
     * **Purpose:** Evaluates whether each required resource has schedule collisions.
     * **Data/parameters:** `resourceId: Long`, `startDate: LocalDate`, `endDate: LocalDate`.
   * **ConflictDetectionService → Database (ResourceAssignmentRepository) :** `findOverlapping(resourceId, startDate, endDate)`
     * **Purpose:** Queries database for overlapping active assignments.
     * **Data/parameters:** `WHERE ra.resource.id = :resourceId AND ra.status IN ('RESERVED', 'CONFIRMED') AND (ra.startDate <= :endDate AND ra.endDate >= :startDate)`.
   * **Database (ResourceAssignmentRepository) → ConflictDetectionService :** `overlappingAssignments`
     * **Purpose:** Returns matching overlapping records.
     * **Data/parameters:** `List<ResourceAssignment>` (empty when no conflict).
   * **ConflictDetectionService → TourOpsController :** `false (no conflict)`
     * **Purpose:** Reports resource is free for the requested timeframe.

5. **TourOpsController → AvailabilityService :** `reserveResource(resourceId, packageId, bookingId, startDate, endDate)`
   * **Purpose:** Allocates and reserves the available resource for the specific booking instance.
   * **Data/parameters:** `resourceId: Long`, `packageId: Long`, `bookingId: Long`, `startDate: LocalDate`, `endDate: LocalDate`.

6. **AvailabilityService → Database (ResourceAssignmentRepository) :** `save(ResourceAssignment(RESERVED))`
   * **Purpose:** Persists the new booking-specific resource assignment with status `RESERVED`.
   * **Data/parameters:** `INSERT INTO resource_assignments (resource_id, package_id, booking_id, start_date, end_date, status) VALUES (..., 'RESERVED')`.

7. **Database (ResourceAssignmentRepository) → AvailabilityService :** `savedAssignment`
   * **Purpose:** Returns persisted resource assignment entity.

8. **AvailabilityService → TourOpsController :** `ResourceAssignment (RESERVED)`
   * **Purpose:** Confirms successful reservation.

### Alternative / Exception Flows

#### Alternative Flow A – Resource Schedule Conflict Detected (ResourceConflictException)

1. **ConflictDetectionService → Database (ResourceAssignmentRepository) :** `findOverlapping(...)` returns non-empty list of conflicting assignments.
2. **ConflictDetectionService → TourOpsController :** `throw ResourceConflictException("Resource {name} is already booked for {dates}")`
   * **Purpose:** Aborts automatic assignment due to double-booking detection.
3. **TourOpsController → AvailabilityService :** `getAvailableResources(startDate, endDate)`
   * **Purpose:** Queries system to discover alternative resources of the same type that are free during the required date range.
   * **Data/parameters:** `startDate: LocalDate`, `endDate: LocalDate`.
4. **AvailabilityService → Database (ResourceRepository) :** `findAvailableResourcesByType(type, startDate, endDate)`
   * **Purpose:** Executes SQL query filtering out any resources with active reservations in the given window.
5. **Database (ResourceRepository) → AvailabilityService :** `List<Resource> availableAlternatives`
   * **Purpose:** Returns available alternative resources.
6. **AvailabilityService → TourOpsController :** `List<Resource> availableAlternatives`
   * **Purpose:** Supplies substitute recommendations to the controller.
7. **TourOpsController → Actor / Manager :** `displayConflictWarningAndAlternatives()`
   * **Purpose:** Renders warning banner displaying conflict details alongside dropdown of suggested alternative resources and dates.

### Return Flow

1. **TourOpsController → Actor / Customer :** `displayBookingConfirmation()`
   * **Purpose:** Confirms booking creation with all resources successfully reserved and schedule calendar updated.


---

# Module 3 – Trip Planning & Quotation

## Use Case UC#5 – Submit Custom Trip Request & Receive Quotation

### Main Success Flow

1. **Customer → requestForm (request-form.html) :** `submitTripRequest(budget, startDate, endDate, interests, numberOfTravelers)`
   * **Purpose:** Customer completes custom trip request form specifying preferences, dates, and budget.
   * **Data/parameters:** `budget: BigDecimal`, `startDate: LocalDate`, `endDate: LocalDate`, `interests: String`, `numberOfTravelers: Integer`.

2. **requestForm (request-form.html) → TripRequestController :** `POST /customer/trip-request/new`
   * **Purpose:** Submits customer request to controller.
   * **Data/parameters:** Bound form DTO.

3. **TripRequestController → TripRequestService :** `submitTripRequest(customerId, customerName, budget, startDate, endDate, interests, numberOfTravelers)`
   * **Purpose:** Calls service layer to create and persist customer inquiry.
   * **Data/parameters:** Customer identifiers and trip criteria.

4. **TripRequestService → TripRequestService :** `validate(budget > 0, dates in future)`
   * **Purpose:** Validates business constraints on budget and dates.

5. **TripRequestService → Database (TripRequestRepository) :** `save(tripRequest)`
   * **Purpose:** Persists trip request with status `SUBMITTED`.
   * **Data/parameters:** `INSERT INTO trip_requests (customer_id, customer_name, budget, start_date, end_date, interests, travelers, status, created_at) VALUES (..., 'SUBMITTED', ...)`.

6. **Database (TripRequestRepository) → TripRequestService :** `tripRequest (SUBMITTED)`
   * **Purpose:** Confirms insertion with generated request ID.

7. **TripRequestService → TripRequestController :** `tripRequest : TripRequest (SUBMITTED)`
   * **Purpose:** Returns created entity.

8. **TripRequestController → Customer :** `redirect:/customer/trip-requests`
   * **Purpose:** Confirms submission to customer and displays list of submitted requests.

9. **Travel Consultant → ConsultantController :** `reviewTripRequest(requestId)`
   * **Purpose:** Consultant opens the quotation builder for a pending trip request.
   * **Data/parameters:** `requestId: Long`.

10. **ConsultantController → SystemConfigService :** `getProfitMarginPercentage()`
    * **Purpose:** Retrieves the system-configured default profit margin rate.
    * **Data/parameters:** Query key `DEFAULT_PROFIT_MARGIN`.

11. **SystemConfigService → Database (SystemConfigRepository) :** `findByConfigKey("DEFAULT_PROFIT_MARGIN")`
    * **Purpose:** Queries database config table.

12. **Database (SystemConfigRepository) → SystemConfigService → ConsultantController :** `15.00`
    * **Purpose:** Returns default profit margin (15.00%).

13. **ConsultantController → Travel Consultant :** `display quotation-builder.html`
    * **Purpose:** Displays interactive quotation builder pre-populated with request criteria, resource cost pickers, and profit margin.

14. **Travel Consultant → ConsultantController :** `selectResources(resourceIds, quantities) and POST createQuotation()`
    * **Purpose:** Consultant selects specific items (hotels, guides, transport), quantities, and custom itinerary notes, then submits quotation.
    * **Data/parameters:** `tripRequestId: Long`, `lines: List<QuotationLineDTO>`, `profitMarginPercent: BigDecimal`, `itineraryNotes: String`.

15. **ConsultantController → QuotationService :** `createQuotation(tripRequestId, consultantId, profitMarginPercent, lines, itineraryNotes)`
    * **Purpose:** Processes quotation calculations and persistence.
    * **Data/parameters:** Line items and pricing parameters.

16. **QuotationService → QuotationService :** Cost Calculations
    * **16.1:** `baseSubtotal = Σ (unitCost * quantity)`
    * **16.2:** `totalCost = CostCalculationUtil.calculateTotalCost(baseSubtotal, profitMarginPercent)`
    * **16.3:** Sets `quotation.status = SENT`.

17. **QuotationService → Database (QuotationRepository) :** `save(quotation)`
    * **Purpose:** Inserts quotation record and its associated child `quotation_lines`.
    * **Data/parameters:** `INSERT INTO quotations (trip_request_id, consultant_id, subtotal, profit_margin, total_cost, status, itinerary_notes) VALUES (...)`.

18. **QuotationService → Database (TripRequestRepository) :** `updateStatus(tripRequest, QUOTED)`
    * **Purpose:** Transitions parent trip request status from `SUBMITTED` to `QUOTED`.
    * **Data/parameters:** `UPDATE trip_requests SET status = 'QUOTED' WHERE id = :tripRequestId`.

19. **QuotationService → ConsultantController :** `quotation : Quotation (SENT)`
    * **Purpose:** Returns saved quotation.

20. **ConsultantController → Travel Consultant :** `redirect:/staff/consultant/trip-requests`
    * **Purpose:** Redirects consultant to trip request dashboard with success confirmation.

21. **Customer → TripRequestController :** `viewQuotation(quotationId)`
    * **Purpose:** Customer reviews the custom quotation and proposed itinerary.
    * **Data/parameters:** `quotationId: Long`.

22. **TripRequestController → Customer :** `display quotation-detail.html`
    * **Purpose:** Renders itemized breakdown of line items, total price, and itinerary details.

23. **Customer → TripRequestController :** `acceptQuotation(quotationId)`
    * **Purpose:** Customer formally accepts the quotation.
    * **Data/parameters:** `quotationId: Long`.

24. **TripRequestController → QuotationService :** `acceptQuotation(quotationId)`
    * **Purpose:** Updates quotation and request records to reflect customer acceptance.
    * **Data/parameters:** `quotationId: Long`.

25. **QuotationService → Database (QuotationRepository) :** `status = APPROVED`
    * **Purpose:** Updates quotation status to `APPROVED`.
    * **Data/parameters:** `UPDATE quotations SET status = 'APPROVED' WHERE id = :quotationId`.

26. **QuotationService → Database (TripRequestRepository) :** `tripRequest.status = ACCEPTED`
    * **Purpose:** Updates trip request status to `ACCEPTED`.
    * **Data/parameters:** `UPDATE trip_requests SET status = 'ACCEPTED' WHERE id = :tripRequestId`.

### Alternative / Exception Flows

#### Alternative Flow A – Invalid Trip Request Data (ValidationException)

1. **TripRequestService → TripRequestService :** `validate(...)` fails due to non-positive budget (`budget <= 0`) or startDate falling in the past.
2. **TripRequestService → TripRequestController :** `throw ValidationException("Budget must be greater than 0 and travel dates must be in the future")`
3. **TripRequestController → requestForm (request-form.html) :** `return "tripplanning/request-form"` with error model
4. **requestForm (request-form.html) → Customer :** Displays form with field validation error indicators.

#### Alternative Flow B – Default Configuration Fallback

1. **SystemConfigService → Database (SystemConfigRepository) :** `findByConfigKey("DEFAULT_PROFIT_MARGIN")` returns `null` or record not found.
2. **SystemConfigService → ConsultantController :** Returns hardcoded system default fallback margin (`15.00%`).

### Return Flow

1. **TripRequestController → Customer :** Renders updated quotation view with status marked `APPROVED` and trip request status marked `ACCEPTED`, ready for formal conversion.

---

## Use Case UC#7 – Convert Quotation to Booking

### Main Success Flow

1. **Travel Consultant → ConsultantController :** `convertToBooking(quotationId)`
   * **Purpose:** Consultant initiates conversion of an approved quotation into an active package and booking.
   * **Data/parameters:** `quotationId: Long`.

2. **ConsultantController → QuotationService :** `convertQuotationToBooking(quotationId)`
   * **Purpose:** Executes domain conversion business logic.
   * **Data/parameters:** `quotationId: Long`.

3. **QuotationService → Database (QuotationRepository) :** `findById(quotationId)`
   * **Purpose:** Retrieves quotation entity and verifies its current status is `APPROVED`.

4. **QuotationService → Database (PackageRepository) :** `save(Package)`
   * **Purpose:** Automatically synthesizes and creates a new `Package` entity record generated from the customized quotation.
   * **Data/parameters:** `name: "Custom Tour: " + customerName`, `origin: PackageOrigin.FROM_QUOTATION`, `status: PackageStatus.PUBLISHED`, `basePrice: quotation.getTotalCost()`.

5. **QuotationService → Database (BookingRepository) :** `save(Booking)`
   * **Purpose:** Creates a new booking linked to the customer and the newly generated package.
   * **Data/parameters:** `customerId: Long`, `packageId: Long`, `startDate: LocalDate`, `endDate: LocalDate`, `totalCost: BigDecimal`, `status: BookingStatus.PENDING_PAYMENT`.

6. **QuotationService → Database (QuotationRepository) :** `updateStatus(quotationId, CONVERTED)`
   * **Purpose:** Marks quotation as `CONVERTED`.
   * **Data/parameters:** `UPDATE quotations SET status = 'CONVERTED' WHERE id = :quotationId`.

7. **QuotationService → Database (TripRequestRepository) :** `updateStatus(tripRequestId, CONVERTED_TO_BOOKING)`
   * **Purpose:** Marks underlying trip request as `CONVERTED_TO_BOOKING`.
   * **Data/parameters:** `UPDATE trip_requests SET status = 'CONVERTED_TO_BOOKING' WHERE id = :tripRequestId`.

8. **QuotationService → ConsultantController :** `booking : Booking (PENDING_PAYMENT)`
   * **Purpose:** Returns the created booking.

### Alternative / Exception Flows

#### Alternative Flow A – Quotation Not Approved (ValidationException)

1. **QuotationService :** Checks `quotation.getStatus() != QuotationStatus.APPROVED`.
2. **QuotationService → ConsultantController :** `throw ValidationException("Only approved quotations can be converted to bookings")`
3. **ConsultantController → Travel Consultant :** `displayErrorMessage("Conversion failed: Quotation must be approved by customer first")`

### Return Flow

1. **ConsultantController → Travel Consultant :** `redirect:/staff/consultant/trip-requests` with `FlashAttribute("successMessage", "Quotation successfully converted to Booking #{bookingId}")`
2. **Travel Consultant :** Views booking record now awaiting customer payment.


---

# Module 4 – Payment & Invoicing

## Use Case UC#8 – Process Payment & Generate Invoice

### Main Success Flow

1. **Customer → paymentForm (payment-form.html) :** `selectPaymentMethod(CREDIT_CARD), enterCardDetails(cardNumber, expiry, cvv)`
   * **Purpose:** Customer selects payment method and inputs payment credentials for a pending booking.
   * **Data/parameters:** `bookingId: Long`, `method: PaymentMethod.CREDIT_CARD`, `cardNumber: String`, `expiryDate: String`, `cvv: String`, `amount: BigDecimal`.

2. **paymentForm (payment-form.html) → PaymentController :** `POST /customer/payment/process processPayment(bookingId, paymentDTO)`
   * **Purpose:** Submits payment request to controller.
   * **Data/parameters:** `bookingId: Long`, `paymentDTO: PaymentDTO`.

3. **PaymentController → PaymentService :** `makePayment(bookingId, customerId, amount, method, cardNumber)`
   * **Purpose:** Initiates payment transaction processing.
   * **Data/parameters:** Transaction parameters.

4. **PaymentService → PaymentGatewayService :** `generateTransactionId()`
   * **Purpose:** Generates unique tracking transaction reference.
   * **Data/parameters:** None.

5. **PaymentGatewayService → PaymentService :** `"TXN-" + timestamp + "-" + uuid`
   * **Purpose:** Returns formatted transaction reference ID.

6. **PaymentService → PaymentGatewayService :** `simulatePayment(cardNumber)`
   * **Purpose:** Communicates with gateway simulation to authorize payment card.
   * **Data/parameters:** `cardNumber: String`.

7. **PaymentGatewayService → PaymentService :** `true (payment successful)`
   * **Purpose:** Card authorization succeeds (card does not end with "0000").

8. **PaymentService → Database (PaymentRepository) :** `findByTransactionId(txnId)`
   * **Purpose:** Verifies idempotency and prevents duplicate charge processing.
   * **Data/parameters:** `txnId: String`.

9. **Database (PaymentRepository) → PaymentService :** `null (no duplicate found)`
   * **Purpose:** Confirms transaction is unique.

10. **PaymentService → PaymentService :** `payment.setStatus(VERIFIED)`, `payment.setProcessedAt(now())`
    * **Purpose:** Updates internal payment state to `VERIFIED`.

11. **PaymentService → Database (PaymentRepository) :** `save(payment)`
    * **Purpose:** Persists verified payment record.
    * **Data/parameters:** `INSERT INTO payments (booking_id, customer_id, amount, method, transaction_id, status, processed_at) VALUES (..., 'VERIFIED', ...)`.

12. **PaymentService → BookingService :** `confirmBooking(bookingId)`
    * **Purpose:** Updates booking status from `PENDING_PAYMENT` to `CONFIRMED`.
    * **Data/parameters:** `bookingId: Long`.

13. **BookingService → Database (BookingRepository) :** `updateStatus(bookingId, CONFIRMED)`
    * **Purpose:** Persists booking confirmation in database.
    * **Data/parameters:** `UPDATE bookings SET status = 'CONFIRMED', updated_at = GETDATE() WHERE id = :bookingId`.

14. **PaymentService → InvoiceService :** `generateInvoice(bookingId)`
    * **Purpose:** Triggers automatic invoice generation for the paid booking.
    * **Data/parameters:** `bookingId: Long`.

15. **InvoiceService → Database (InvoiceRepository) :** `save(Invoice)`
    * **Purpose:** Generates invoice number `INV-{year}-{uuid}`, sets status `PAID`, `dueDate = today + 7 days`, and persists record.
    * **Data/parameters:** `INSERT INTO invoices (booking_id, invoice_number, amount, status, issue_date, due_date) VALUES (..., 'INV-2026-XXXX', ..., 'PAID', ...)`.

16. **Database (InvoiceRepository) → InvoiceService → PaymentService :** `invoice : Invoice (PAID)`
    * **Purpose:** Returns generated invoice entity.

17. **PaymentService → PaymentController :** `payment (VERIFIED)`
    * **Purpose:** Returns completed payment confirmation.

### Alternative / Exception Flows

#### Alternative Flow A – Payment Declined by Gateway

1. **PaymentService → PaymentGatewayService :** `simulatePayment(cardNumber)` where card number ends in `"0000"`.
2. **PaymentGatewayService → PaymentService :** `false (declined)`
3. **PaymentService → PaymentService :** `payment.setStatus(DECLINED)`
4. **PaymentService → Database (PaymentRepository) :** `save(payment)` (records declined attempt)
5. **PaymentService → PaymentController :** `payment (DECLINED)`
6. **PaymentController → Customer :** `redirect:/customer/booking/{id}/payment` with `FlashAttribute("errorMessage", "Payment declined by issuing bank. Please check card details or try another card.")`

#### Alternative Flow B – Duplicate Payment Attempt (DuplicatePaymentException)

1. **PaymentService → Database (PaymentRepository) :** `findByTransactionId(txnId)` finds an existing verified payment record.
2. **PaymentService → PaymentController :** `throw DuplicatePaymentException("Payment already processed for transaction: " + txnId)`
3. **PaymentController → Customer :** Displays duplicate payment warning preventing double charging.

### Return Flow

1. **PaymentController → Customer :** `redirect:/customer/booking/{id}` with `FlashAttribute("successMessage", "Payment processed successfully! Invoice INV-XXXX generated.")`
2. **Customer :** Views confirmed booking status with downloadable paid invoice.

---

## Use Case UC#9 – Process Refund Request

### Main Success Flow

1. **Customer → PaymentController :** `submitRefundRequest(bookingId, reason)`
   * **Purpose:** Customer requests cancellation and refund for a confirmed booking.
   * **Data/parameters:** `bookingId: Long`, `reason: String`.

2. **PaymentController → RefundService :** `requestRefund(bookingId, customerId, customerName, reason)`
   * **Purpose:** Validates eligibility and records refund request.
   * **Data/parameters:** Refund submission parameters.

3. **RefundService → Database (BookingRepository) :** `findById(bookingId)`
   * **Purpose:** Validates booking exists and is not already `CANCELLED`.

4. **RefundService → Database (PaymentRepository) :** `findByBookingIdAndStatus(bookingId, VERIFIED)`
   * **Purpose:** Verifies that a verified payment exists to refund against.

5. **RefundService → Database (RefundRepository) :** `findByBookingId(bookingId)`
   * **Purpose:** Asserts no prior active refund request exists for this booking.

6. **RefundService → Database (RefundRepository) :** `save(Refund)`
   * **Purpose:** Persists refund request with status `REQUESTED` and `requestedAmount = payment.getAmount()`.
   * **Data/parameters:** `INSERT INTO refunds (booking_id, customer_id, customer_name, requested_amount, reason, status) VALUES (..., 'REQUESTED')`.

7. **Database (RefundRepository) → RefundService → PaymentController :** `refund : Refund (REQUESTED)`
   * **Purpose:** Returns created refund request record.

8. **PaymentController → Customer :** `redirect:/customer/bookings` with success message ("Refund request submitted for review").

9. **Finance Officer → RefundService :** `approveRefund(refundId, decisionReason)`
   * **Purpose:** Finance Officer reviews and approves refund request.
   * **Data/parameters:** `refundId: Long`, `decisionReason: String`.

10. **RefundService → RefundService :** Business Logic Execution
    * Sets `approvedAmount = requestedAmount` (100% full refund policy).
    * Sets `status = APPROVED`.
    * Generates confirmation code `REF-{uuid}`.
    * Records `reviewedAt = now()`.

11. **RefundService → BookingService :** `cancelBooking(bookingId)`
    * **Purpose:** Cancels the underlying booking and triggers release of all assigned resources.
    * **Data/parameters:** `bookingId: Long`.

12. **BookingService → Database (BookingRepository) :** `updateStatus(bookingId, CANCELLED)`
    * **Purpose:** Updates booking status to `CANCELLED`.

13. **BookingService → AvailabilityService :** `releaseAssignmentsForBooking(bookingId)`
    * **Purpose:** Releases vehicle, driver, guide, and hotel room reservations.
    * **Data/parameters:** `bookingId: Long`.

14. **AvailabilityService → Database (ResourceAssignmentRepository) :** `updateStatusByBooking(bookingId, RELEASED)`
    * **Purpose:** Frees resource calendar slots.
    * **Data/parameters:** `UPDATE resource_assignments SET status = 'RELEASED' WHERE booking_id = :bookingId`.

15. **RefundService → Database (RefundRepository) :** `save(refund)`
    * **Purpose:** Saves updated refund record with approval code and timestamp.

16. **RefundService → Finance Officer :** `refund (APPROVED) + confirmationCode`
    * **Purpose:** Confirms approval to Finance Officer.

### Alternative / Exception Flows

#### Alternative Flow A – Finance Officer Rejects Refund

1. **Finance Officer → RefundService :** `rejectRefund(refundId, decisionReason)`
2. **RefundService → RefundService :** Sets `status = REJECTED`, `decisionReason = decisionReason`, `reviewedAt = now()`.
3. **RefundService → Database (RefundRepository) :** `save(refund)`
   * **Purpose:** Updates refund record status to `REJECTED`.
4. **RefundService → Finance Officer :** `refund (REJECTED)` (booking remains active).

### Return Flow

1. **RefundService → Finance Officer :** Displays confirmation of refund processing (approval with refund code or rejection notice).


---

# Module 5 – Customer Communication & Support

## Use Case UC#10 – Submit Inquiry / Complaint / Review

### Main Success Flow

1. **Customer → ticketForm (submit-ticket.html) :** `fillTicketForm(subject, category, inquiryType, message, bookingId)`
   * **Purpose:** Customer enters support ticket details.
   * **Data/parameters:** `subject: String`, `category: TicketCategory (BOOKING_INQUIRY, PAYMENT_ISSUE, TOUR_FEEDBACK, GENERAL_COMPLAINT)`, `inquiryType: InquiryType (INQUIRY, COMPLAINT, FEEDBACK)`, `message: String`, `bookingId: Long (optional)`.

2. **ticketForm (submit-ticket.html) → TicketController :** `POST /customer/support/ticket/new`
   * **Purpose:** Submits ticket payload to controller.
   * **Data/parameters:** Form submission data.

3. **TicketController → TicketService :** `createTicket(customerId, customerName, email, subject, category, inquiryType, message, bookingId)`
   * **Purpose:** Delegating creation and intelligent routing to service layer.
   * **Data/parameters:** Ticket attributes.

4. **TicketService → TicketService :** `validate(subject, message, category)`
   * **Purpose:** Validates mandatory fields are present and not blank.

5. **TicketService → TicketRoutingService :** `routeTicket(category, inquiryType)`
   * **Purpose:** Automatically resolves responsible department and SLA priority based on ticket semantics.
   * **Data/parameters:** `category: TicketCategory`, `inquiryType: InquiryType`.

6. **TicketRoutingService → TicketService :** `RoutingDecision(department, priority)`
   * **Purpose:** Returns routing mapping (e.g., `PAYMENT_ISSUE` → `DEPARTMENT_FINANCE`, `COMPLAINT` → `PRIORITY_HIGH`).
   * **Data/parameters:** `department: TicketDepartment`, `priority: TicketPriority`.

7. **TicketService → Database (TicketRepository) :** `save(Ticket)`
   * **Purpose:** Persists new ticket entity with status `OPEN`.
   * **Data/parameters:** `INSERT INTO tickets (customer_id, customer_name, email, subject, category, inquiry_type, department, priority, message, status, created_at) VALUES (..., 'OPEN', ...)`.

8. **Database (TicketRepository) → TicketService :** `ticket : Ticket (OPEN, ticketId)`
   * **Purpose:** Returns persisted ticket with generated ID.

9. **TicketService → TicketController :** `ticket`
   * **Purpose:** Confirms creation to controller.

### Alternative / Exception Flows

#### Alternative Flow A – Ticket Validation Failure

1. **TicketService → TicketService :** Validation fails (e.g., subject or message is empty).
2. **TicketService → TicketController :** `throw ValidationException("Subject and message are required")`
3. **TicketController → ticketForm (submit-ticket.html) :** Re-renders form with field error indicators.

### Return Flow

1. **TicketController → Customer :** `redirect:/customer/support/tickets` with `FlashAttribute("successMessage", "Support ticket #TK-" + id + " submitted successfully")`
2. **Customer :** Views ticket in their active inquiries list.

---

## Use Case UC#11 – Track Inquiry / Complaint Status

### Main Success Flow

1. **Customer → TicketController :** `viewMyTickets()`
   * **Purpose:** Customer navigates to support portal to review ticket history.
   * **Data/parameters:** Authenticated customer session.

2. **TicketController → TicketService :** `getTicketsByCustomer(customerId)`
   * **Purpose:** Fetches all inquiries created by the customer.
   * **Data/parameters:** `customerId: Long`.

3. **TicketService → Database (TicketRepository) :** `findByCustomerIdOrderByCreatedAtDesc(customerId)`
   * **Purpose:** Queries ticket records for customer in reverse chronological order.

4. **Database (TicketRepository) → TicketService → TicketController :** `List<Ticket>`
   * **Purpose:** Returns list of tickets with current statuses (`OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`).

5. **TicketController → Customer :** `display customer-tickets.html`
   * **Purpose:** Renders ticket overview table.

6. **Customer → TicketController :** `viewTicketDetail(ticketId)`
   * **Purpose:** Customer opens detailed conversation history of a specific ticket.
   * **Data/parameters:** `ticketId: Long`.

7. **TicketController → TicketService :** `getTicketById(ticketId)` and `getReplies(ticketId)`
   * **Purpose:** Retrieves ticket entity and all threaded discussion replies.
   * **Data/parameters:** `ticketId: Long`.

8. **TicketService → Database (TicketRepository) :** `findById(ticketId)`
   * **Purpose:** Retrieves ticket master record.

9. **TicketService → Database (TicketReplyRepository) :** `findByTicketIdOrderByCreatedAtAsc(ticketId)`
   * **Purpose:** Retrieves chronological thread of customer and staff replies.

10. **Database → TicketService → TicketController :** `ticket + List<TicketReply>`
    * **Purpose:** Returns composite ticket thread data.

11. **TicketController → Customer :** `display customer-ticket-detail.html`
    * **Purpose:** Displays ticket details, metadata timeline, and reply thread.

12. **Optional Flow [Customer Adds Follow-Up Reply]**
    * **Customer → TicketController :** `replyAsCustomer(ticketId, message)`
    * **TicketController → TicketService :** `addReply(ticketId, userId, name, message, isStaffReply=false)`
    * **TicketService → Database (TicketReplyRepository) :** `save(TicketReply)`
    * **Database (TicketReplyRepository) → TicketService → TicketController :** Confirms reply saved.
    * **TicketController → Customer :** Refreshes ticket thread with new reply appended.

13. **Customer Relations Officer Response Flow**
    * **Customer Relations Officer → SupportStaffController :** `staffReply(ticketId, message)`
      * **Purpose:** Staff officer provides support reply.
      * **Data/parameters:** `ticketId: Long`, `message: String`.
    * **SupportStaffController → TicketService :** `addReply(ticketId, staffId, staffName, message, isStaffReply=true)`
      * **Purpose:** Appends staff message; auto-transitions ticket status from `OPEN` to `IN_PROGRESS`.
    * **TicketService → Database (TicketReplyRepository) :** `save(TicketReply)`
    * **TicketService → Database (TicketRepository) :** `updateStatus(ticketId, IN_PROGRESS)` (if currently `OPEN`)
    * **TicketService → SupportStaffController → Customer Relations Officer :** Confirms response logged.

14. **Customer Relations Officer Resolution Flow**
    * **Customer Relations Officer → SupportStaffController :** `updateTicketStatus(ticketId, RESOLVED)`
      * **Purpose:** Marks inquiry as resolved.
    * **SupportStaffController → TicketService :** `updateStatus(ticketId, RESOLVED)`
      * **Purpose:** Sets status to `RESOLVED` and populates `resolvedAt = now()`.
    * **TicketService → Database (TicketRepository) :** `save(ticket)`
    * **TicketService → SupportStaffController → Customer Relations Officer :** Confirms resolution.

15. **Optional Flow [Customer Closes Ticket]**
    * **Customer → TicketController :** `updateStatus(ticketId, CLOSED)`
      * **Purpose:** Customer confirms satisfaction and closes resolved ticket.
    * **TicketController → TicketService :** `updateStatus(ticketId, CLOSED)`
      * **Purpose:** Sets status to `CLOSED` and records `closedAt = now()`.
    * **TicketService → Database (TicketRepository) :** `save(ticket)`
    * **TicketService → TicketController → Customer :** Confirms ticket closure.

### Alternative / Exception Flows

#### Alternative Flow A – Ticket Not Found or Unauthorized Access

1. **TicketService → Database (TicketRepository) :** `findById(ticketId)` returns null or customerId does not match logged-in customer.
2. **TicketService → TicketController :** `throw UnauthorizedException("You do not have permission to view this ticket")`
3. **TicketController → Customer :** Redirects to `/customer/support/tickets` with error banner: "Ticket not found or access denied."

#### Alternative Flow B – Attempting Reply on Closed Ticket

1. **TicketService :** Evaluates `ticket.getStatus() == TicketStatus.CLOSED`.
2. **TicketService → TicketController :** `throw ValidationException("Replies cannot be added to a closed ticket. Please submit a new inquiry.")`
3. **TicketController → Customer :** Re-renders ticket detail page with warning message and disables reply form.

### Return Flow

1. **TicketController → Customer :** Renders updated ticket thread reflecting current state (`RESOLVED` or `CLOSED`).


---

# Module 6 – User & Account Management

## Use Case UC#15 – Create Staff Account

### Main Success Flow

1. **IT Systems Officer → adminPanel (user-form.html) :** `navigate(/admin/user/new)`
   * **Purpose:** IT Systems Officer opens staff creation interface.
   * **Data/parameters:** Authenticated admin session (`ROLE_IT_SYSTEMS_OFFICER` or `ROLE_ADMIN`).

2. **adminPanel (user-form.html) → IT Systems Officer :** `displayUserForm()`
   * **Purpose:** Displays staff account registration form.
   * **Data/parameters:** Form inputs for `name`, `email`, `password`, `role` (`TOUR_OPS_MANAGER`, `TRAVEL_CONSULTANT`, `FINANCE_OFFICER`, `CUSTOMER_RELATIONS_OFFICER`, `IT_SYSTEMS_OFFICER`), and `phoneNumber`.

3. **IT Systems Officer → adminPanel (user-form.html) :** `enterStaffDetails(email, name, password, role, phoneNumber)`
   * **Purpose:** Enters staff user profile information and assigns role.
   * **Data/parameters:** `email: String`, `name: String`, `password: String`, `role: UserRole`, `phoneNumber: String`.

4. **adminPanel (user-form.html) → AdminController :** `POST /admin/user/new createStaffUser(staffUserDTO)`
   * **Purpose:** Submits staff user data to admin controller.
   * **Data/parameters:** Bound `StaffUserDTO`.

5. **AdminController → UserService :** `createStaffUser(email, name, password, role, phone, adminId, adminEmail, ipAddress)`
   * **Purpose:** Executes staff creation, validation, password hashing, and audit logging.
   * **Data/parameters:** Staff attributes and administrator audit context.

6. **UserService → Database (UserRepository) :** `existsByEmail(email)`
   * **Purpose:** Verifies email address is unique in the system.
   * **Data/parameters:** `email: String`.

7. **Database (UserRepository) → UserService :** `false (email is unique)`
   * **Purpose:** Confirms no duplicate user exists.

8. **UserService → AuthService :** `isPasswordValid(password)`
   * **Purpose:** Verifies password complexity against security policy (minimum 8 characters, at least 1 uppercase letter, 1 digit, and 1 special character).
   * **Data/parameters:** `password: String`.

9. **AuthService → UserService :** `true (password policy satisfied)`
   * **Purpose:** Confirms valid password strength.

10. **UserService → UserService :** `passwordEncoder.encode(password)`
    * **Purpose:** Hashes plaintext password using BCrypt algorithm with secure salt.
    * **Data/parameters:** `rawPassword` → `bcryptHash: String`.

11. **UserService → Database (UserRepository) :** `save(User)`
    * **Purpose:** Persists staff user record with assigned role and status `ACTIVE`.
    * **Data/parameters:** `INSERT INTO users (email, name, password_hash, role, status, phone_number, created_at, updated_at) VALUES (..., :bcryptHash, :role, 'ACTIVE', ...)`.

12. **Database (UserRepository) → UserService :** `savedUser`
    * **Purpose:** Returns saved user entity with generated ID.

13. **UserService → AuditService :** `logAction(adminId, "STAFF_CREATED", "Created " + role + " account for " + email)`
    * **Purpose:** Records an immutable audit log entry for security and compliance.
    * **Data/parameters:** `adminId: Long`, `actionType: "STAFF_CREATED"`, `details: String`.

14. **AuditService → Database (UserActionRepository) :** `save(UserAction)`
    * **Purpose:** Persists audit log record to `user_actions` table.
    * **Data/parameters:** `INSERT INTO user_actions (user_id, action_type, details, ip_address, created_at) VALUES (...)`.

15. **AuditService → UserService :** `audit log recorded`
    * **Purpose:** Confirms audit log persistence.

16. **UserService → AdminController :** `staffUser : User (ACTIVE, role assigned)`
    * **Purpose:** Returns created user to controller.

### Alternative / Exception Flows

#### Alternative Flow A – Duplicate Email Detected

1. **UserService → Database (UserRepository) :** `existsByEmail(email)` returns `true`.
2. **UserService → AdminController :** `throw ValidationException("A user with this email address already exists")`
3. **AdminController → adminPanel (user-form.html) :** Re-renders form with error message.

#### Alternative Flow B – Password Policy Violation

1. **UserService → AuthService :** `isPasswordValid(password)` returns `false`.
2. **UserService → AdminController :** `throw ValidationException("Password does not meet complexity requirements")`
3. **AdminController → adminPanel (user-form.html) :** Re-renders form with password complexity guidelines.

### Return Flow

1. **AdminController → IT Systems Officer :** `redirect:/admin/users` with `FlashAttribute("successMessage", "Staff account created successfully for " + email)`
2. **IT Systems Officer :** Views updated staff user directory.

---

## Use Case UC#12 – Customer Registration

### Main Success Flow

1. **Customer → registerForm (register.html) :** `navigate(/auth/register)`
   * **Purpose:** Guest visitor accesses the public customer self-registration page.
   * **Data/parameters:** HTTP GET request.

2. **registerForm (register.html) → Customer :** `displayRegistrationForm()`
   * **Purpose:** Renders customer sign-up form.
   * **Data/parameters:** Form inputs for `name`, `email`, `password`, `confirmPassword`, `phoneNumber`.

3. **Customer → registerForm (register.html) :** `enterRegistrationDetails(email, name, password, phoneNumber)`
   * **Purpose:** Customer enters account details and submits registration.
   * **Data/parameters:** `email: String`, `name: String`, `password: String`, `phoneNumber: String`.

4. **registerForm (register.html) → AuthController :** `POST /auth/register registerUser(registerDTO)`
   * **Purpose:** Submits registration payload to authentication controller.
   * **Data/parameters:** `registerDTO: RegisterDTO`.

5. **AuthController → UserService :** `registerCustomer(email, name, rawPassword, phoneNumber)`
   * **Purpose:** Processes customer onboarding and entity creation.
   * **Data/parameters:** Customer registration parameters.

6. **UserService → Database (UserRepository) :** `existsByEmail(email)`
   * **Purpose:** Checks for existing accounts registered under the provided email.
   * **Data/parameters:** `email: String`.

7. **Database (UserRepository) → UserService :** `false (unique)`
   * **Purpose:** Confirms email is available for registration.

8. **UserService → AuthService :** `isPasswordValid(password)`
   * **Purpose:** Evaluates password complexity.
   * **Data/parameters:** `password: String`.

9. **AuthService → UserService :** `true`
   * **Purpose:** Confirms password passes security validation.

10. **UserService → UserService :** `passwordEncoder.encode(password)`
    * **Purpose:** Hashes password with BCrypt.

11. **UserService → Database (UserRepository) :** `save(User)`
    * **Purpose:** Persists customer entity with role `CUSTOMER` and status `ACTIVE`.
    * **Data/parameters:** `INSERT INTO users (email, name, password_hash, role, status, phone_number, created_at) VALUES (..., 'CUSTOMER', 'ACTIVE', ...)`.

12. **Database (UserRepository) → UserService :** `savedUser`
    * **Purpose:** Returns saved customer user entity with generated ID.

13. **UserService → AuditService :** `logAction(userId, "REGISTER", "New customer registered: " + email)`
    * **Purpose:** Records user registration event in audit log.
    * **Data/parameters:** `userId: Long`, `action: "REGISTER"`.

14. **AuditService → Database (UserActionRepository) :** `save(UserAction)`
    * **Purpose:** Persists registration audit log entry.

15. **AuditService → UserService → AuthController :** `customerUser : User (ACTIVE, CUSTOMER)`
    * **Purpose:** Confirms successful customer creation.

### Alternative / Exception Flows

#### Alternative Flow A – Registration Failure (Email In Use or Password Weak)

1. **UserService :** Detects `existsByEmail(email) == true` or `isPasswordValid(password) == false`.
2. **UserService → AuthController :** `throw ValidationException(errorMessage)`
3. **AuthController → registerForm (register.html) :** `return "auth/register"` with error message model
4. **registerForm (register.html) → Customer :** Displays registration form with highlighted errors.

### Return Flow

1. **AuthController → Customer :** `redirect:/auth/login?registered=true`
2. **Customer :** Navigates to login page showing banner: "Registration successful! You may now log in with your credentials."


---

# Complete Master Flow

The following concise chronological list outlines all major interactions across the 6 modules of the Island Trails Lanka Tourism Management System:

1. Tour Operations Manager → packageForm : navigate(/staff/tour-ops/package/new)
2. packageForm → Tour Operations Manager : displayPackageForm()
3. Tour Operations Manager → packageForm : enterPackageDetails(name, destination, price, duration, image, resourceIds)
4. packageForm → PackageController : POST createPackage(packageDTO)
5. PackageController → PackageController : validate(name, basePrice, durationDays)
6. PackageController → ConflictDetectionService : hasConflict(resourceId, startDate, endDate)
7. ConflictDetectionService → Database (ResourceAssignmentRepository) : findOverlapping(resourceId, startDate, endDate)
8. Database (ResourceAssignmentRepository) → ConflictDetectionService : List<ResourceAssignment> (empty)
9. ConflictDetectionService → PackageController : false (no conflict)
10. PackageController → PackageService : createPackage(...)
11. PackageService → Package : new Package(...)
12. PackageService → Database (PackageRepository) : save(Package (status=DRAFT))
13. Database (PackageRepository) → PackageService : savedPkg : Package (status=DRAFT)
14. PackageController → AvailabilityService : reserveResource(resourceId, packageId, null, startDate, endDate)
15. AvailabilityService → Database (ResourceAssignmentRepository) : save(ResourceAssignment (status=RESERVED))
16. Tour Operations Manager → PackageController : updatePackageStatus(packageId, PUBLISHED)
17. PackageController → General Manager : notifyApprovalRequired(packageId)
18. General Manager → PackageService : approvePackage(packageId)
19. PackageService → Database (PackageRepository) : updateStatus(packageId, PUBLISHED)
20. PackageController → Tour Operations Manager : redirect:/staff/tour-ops/packages (successMessage)
21. Tour Operations Manager → resourceForm : navigate(/staff/tour-ops/resource/new)
22. resourceForm → Tour Operations Manager : displayResourceForm()
23. Tour Operations Manager → resourceForm : enterResourceDetails(type, name, unitCost, plateNumber, seatCapacity)
24. resourceForm → TourOpsController : POST createResource(resource)
25. TourOpsController → ResourceService : createResource(resource)
26. ResourceService → ResourceService : validate(name, unitCost, type)
27. ResourceService → Database (ResourceRepository) : save(Resource (status=ACTIVE))
28. Database (ResourceRepository) → ResourceService : savedResource : Resource
29. ResourceService → TourOpsController : savedResource
30. TourOpsController → Tour Operations Manager : redirect:/staff/tour-ops/resources (successMessage)
31. Customer / Manager → TourOpsController : createBooking(customerId, packageId, startDate, endDate, travelers)
32. TourOpsController → Database (ResourceAssignmentRepository) : findByPackageId(packageId)
33. Database (ResourceAssignmentRepository) → TourOpsController : List<ResourceAssignment>
34. TourOpsController → ConflictDetectionService : hasConflict(resourceId, startDate, endDate)
35. ConflictDetectionService → Database (ResourceAssignmentRepository) : findOverlapping(resourceId, startDate, endDate)
36. Database (ResourceAssignmentRepository) → ConflictDetectionService : List<ResourceAssignment> (empty)
37. ConflictDetectionService → TourOpsController : false (no conflict)
38. TourOpsController → AvailabilityService : reserveResource(resourceId, packageId, bookingId, startDate, endDate)
39. AvailabilityService → Database (ResourceAssignmentRepository) : save(ResourceAssignment (status=RESERVED))
40. TourOpsController → Customer / Manager : displayBookingConfirmation()
41. Customer → requestForm : submitTripRequest(budget, startDate, endDate, interests, travelers)
42. requestForm → TripRequestController : POST /customer/trip-request/new
43. TripRequestController → TripRequestService : submitTripRequest(...)
44. TripRequestService → TripRequestService : validate(budget > 0, dates in future)
45. TripRequestService → Database (TripRequestRepository) : save(TripRequest (status=SUBMITTED))
46. Database (TripRequestRepository) → TripRequestService : tripRequest (SUBMITTED)
47. TripRequestController → Customer : redirect:/customer/trip-requests
48. Travel Consultant → ConsultantController : reviewTripRequest(requestId)
49. ConsultantController → SystemConfigService : getProfitMarginPercentage()
50. SystemConfigService → Database (SystemConfigRepository) : findByConfigKey("DEFAULT_PROFIT_MARGIN")
51. SystemConfigService → ConsultantController : 15.00
52. ConsultantController → Travel Consultant : display quotation-builder.html
53. Travel Consultant → ConsultantController : selectResources(lines, margin) and POST createQuotation()
54. ConsultantController → QuotationService : createQuotation(tripRequestId, consultantId, margin, lines)
55. QuotationService → QuotationService : CostCalculationUtil.calculateTotalCost(subtotal, margin)
56. QuotationService → Database (QuotationRepository) : save(Quotation (status=SENT))
57. QuotationService → Database (TripRequestRepository) : updateStatus(tripRequestId, QUOTED)
58. QuotationService → ConsultantController : quotation : Quotation (SENT)
59. Customer → TripRequestController : viewQuotation(quotationId)
60. TripRequestController → Customer : display quotation-detail.html
61. Customer → TripRequestController : acceptQuotation(quotationId)
62. TripRequestController → QuotationService : acceptQuotation(quotationId)
63. QuotationService → Database (QuotationRepository) : updateStatus(quotationId, APPROVED)
64. QuotationService → Database (TripRequestRepository) : updateStatus(tripRequestId, ACCEPTED)
65. Travel Consultant → ConsultantController : convertToBooking(quotationId)
66. ConsultantController → QuotationService : convertQuotationToBooking(quotationId)
67. QuotationService → Database (PackageRepository) : save(Package (origin=FROM_QUOTATION, status=PUBLISHED))
68. QuotationService → Database (BookingRepository) : save(Booking (status=PENDING_PAYMENT))
69. QuotationService → Database (QuotationRepository) : updateStatus(quotationId, CONVERTED)
70. QuotationService → Database (TripRequestRepository) : updateStatus(tripRequestId, CONVERTED_TO_BOOKING)
71. ConsultantController → Travel Consultant : redirect:/staff/consultant/trip-requests (successMessage)
72. Customer → paymentForm : selectPaymentMethod(CREDIT_CARD), enterCardDetails(...)
73. paymentForm → PaymentController : POST processPayment(bookingId, paymentDTO)
74. PaymentController → PaymentService : makePayment(bookingId, customerId, amount, method, cardNumber)
75. PaymentService → PaymentGatewayService : generateTransactionId()
76. PaymentGatewayService → PaymentService : "TXN-" + timestamp + "-" + uuid
77. PaymentService → PaymentGatewayService : simulatePayment(cardNumber)
78. PaymentGatewayService → PaymentService : true (payment approved)
79. PaymentService → Database (PaymentRepository) : findByTransactionId(txnId) (duplicate check)
80. PaymentService → Database (PaymentRepository) : save(Payment (status=VERIFIED))
81. PaymentService → BookingService : confirmBooking(bookingId)
82. BookingService → Database (BookingRepository) : updateStatus(bookingId, CONFIRMED)
83. PaymentService → InvoiceService : generateInvoice(bookingId)
84. InvoiceService → Database (InvoiceRepository) : save(Invoice (status=PAID, number=INV-2026-XXXX))
85. PaymentController → Customer : redirect:/customer/booking/{id} (successMessage)
86. Customer → PaymentController : submitRefundRequest(bookingId, reason)
87. PaymentController → RefundService : requestRefund(bookingId, customerId, customerName, reason)
88. RefundService → Database (BookingRepository) : findById(bookingId) (validates not cancelled)
89. RefundService → Database (PaymentRepository) : findByBookingIdAndStatus(bookingId, VERIFIED)
90. RefundService → Database (RefundRepository) : save(Refund (status=REQUESTED))
91. Finance Officer → RefundService : approveRefund(refundId, decisionReason)
92. RefundService → BookingService : cancelBooking(bookingId)
93. BookingService → Database (BookingRepository) : updateStatus(bookingId, CANCELLED)
94. BookingService → AvailabilityService : releaseAssignmentsForBooking(bookingId)
95. AvailabilityService → Database (ResourceAssignmentRepository) : updateStatusByBooking(bookingId, RELEASED)
96. RefundService → Database (RefundRepository) : save(Refund (status=APPROVED, code=REF-XXXX))
97. Customer → ticketForm : fillTicketForm(subject, category, inquiryType, message)
98. ticketForm → TicketController : POST /customer/support/ticket/new
99. TicketController → TicketService : createTicket(...)
100. TicketService → TicketService : validate(subject, message, category)
101. TicketService → TicketRoutingService : routeTicket(category, inquiryType)
102. TicketRoutingService → TicketService : RoutingDecision(department, priority)
103. TicketService → Database (TicketRepository) : save(Ticket (status=OPEN))
104. Customer → TicketController : viewMyTickets()
105. TicketController → TicketService : getTicketsByCustomer(customerId)
106. Database (TicketRepository) → TicketService → TicketController : List<Ticket>
107. Customer → TicketController : viewTicketDetail(ticketId)
108. TicketController → TicketService : getTicketById(ticketId) + getReplies(ticketId)
109. Database (TicketReplyRepository) → TicketService → TicketController : ticket + List<TicketReply>
110. Customer Relations Officer → SupportStaffController : staffReply(ticketId, message)
111. SupportStaffController → TicketService : addReply(ticketId, staffId, staffName, message, isStaffReply=true)
112. TicketService → Database (TicketReplyRepository) : save(TicketReply)
113. TicketService → Database (TicketRepository) : updateStatus(ticketId, IN_PROGRESS)
114. Customer Relations Officer → SupportStaffController : updateTicketStatus(ticketId, RESOLVED)
115. SupportStaffController → TicketService : updateStatus(ticketId, RESOLVED)
116. Customer → TicketController : updateStatus(ticketId, CLOSED)
117. TicketController → TicketService : updateStatus(ticketId, CLOSED)
118. IT Systems Officer → adminPanel : navigate(/admin/user/new)
119. adminPanel → IT Systems Officer : displayUserForm()
120. IT Systems Officer → adminPanel : enterStaffDetails(email, name, password, role, phone)
121. adminPanel → AdminController : POST createStaffUser(staffUserDTO)
122. AdminController → UserService : createStaffUser(...)
123. UserService → Database (UserRepository) : existsByEmail(email)
124. UserService → AuthService : isPasswordValid(password)
125. UserService → UserService : passwordEncoder.encode(password)
126. UserService → Database (UserRepository) : save(User (status=ACTIVE, role=role))
127. UserService → AuditService : logAction(adminId, "STAFF_CREATED", details)
128. AuditService → Database (UserActionRepository) : save(UserAction)
129. AdminController → IT Systems Officer : redirect:/admin/users (successMessage)
130. Customer → registerForm : navigate(/auth/register)
131. registerForm → Customer : displayRegistrationForm()
132. Customer → registerForm : enterRegistrationDetails(email, name, password, phone)
133. registerForm → AuthController : POST /auth/register registerUser(registerDTO)
134. AuthController → UserService : registerCustomer(email, name, rawPassword, phone)
135. UserService → Database (UserRepository) : existsByEmail(email)
136. UserService → AuthService : isPasswordValid(password)
137. UserService → UserService : passwordEncoder.encode(password)
138. UserService → Database (UserRepository) : save(User (status=ACTIVE, role=CUSTOMER))
139. UserService → AuditService : logAction(userId, "REGISTER", details)
140. AuditService → Database (UserActionRepository) : save(UserAction)
141. AuthController → Customer : redirect:/auth/login?registered=true

