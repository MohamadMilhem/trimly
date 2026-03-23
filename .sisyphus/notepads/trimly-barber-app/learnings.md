## [2026-03-23 HH:MM] Task: T8.3 - Edit Profile Functionality in ProfileFragment

**What worked**:
- Added `currentProfile` class field to store ProfileEntity from observer
- Modified getUserProfile() observer to populate currentProfile before setting UI text
- Implemented save button OnClickListener with handleSaveProfile() helper method
- Validation: displayName NOT empty (trimmed), phone optional but valid if provided
- Phone regex pattern: `^[+0-9\-\s()]+$` with minimum 7 characters for realistic numbers
- ProfileEntity constructor: `new ProfileEntity(id, userId, displayName, phone, profileImageUri)` preserves id and image URL
- Resource<Void> observer pattern: LOADING (disable button) → SUCCESS (Toast + re-enable) → ERROR (Toast + re-enable)
- String resources added to both values/strings.xml and values-ar/strings.xml (3 new strings each)

**Gotchas**:
- ProfileEntity.getPhone() not getPhoneNumber() - matched actual entity from T8.2 implementation
- Must store currentProfile in class field, not local variable in observer - needed for save button handler
- Button must be findViewById AFTER view passed to onViewCreated() - tried before inflated view initially
- Phone validation is optional - empty phone allowed, but if provided must match regex
- Must use getProfileImageUri() not getProfileImageUrl() - matched actual entity field name
- SaveButton must be re-enabled in BOTH SUCCESS and ERROR cases - not just SUCCESS

**Implementation details**:
- Added imports: Toast, MaterialButton, ProfileEntity, InputValidator
- isValidPhone() helper method implements phone regex with length check (7+ chars)
- handleSaveProfile() method extracts from input, validates, constructs updated entity, observes Resource
- Used requireContext() for Toast creation (proper Fragment context usage)
- Trim whitespace from inputs before validation: displayName.getText().toString().trim()
- Phone nullable handling: `phone.isEmpty() ? null : phone` in ProfileEntity constructor
- Resource observation follows BookingsFragment pattern from Phase 7

**For future tasks**:
- Profile editing now functional in ProfileFragment
- Phone validation regex `^[+0-9\-\s()]+$` works for international formats (e.g., "+970-1234567", "(123) 456-7890")
- String resources fully localized (English + Arabic)
- Button state management prevents double-submission during LOADING
- Success Toast confirms update to user
- Error Toast displays error message from ViewModel

**Architecture Notes**:
- ProfileViewModel.updateProfile() already implemented in T8.1 with proper threading
- Follows MVC pattern: Fragment handles UI, ViewModel handles DAO calls via Repository
- Resource wrapper enables consistent loading/success/error handling across app
- All database operations happen on background thread (Repository handles threading)
- Toast for feedback matches existing patterns from AuthViewModel (T2.5)

---

## [2026-03-23 13:45] Task: T8.4 - Logout Functionality in ProfileFragment

**What worked**:
- Added logout button initialization in onViewCreated() after saveButton declaration
- Implemented handleLogout() method following exact same Resource<Void> observer pattern as handleSaveProfile()
- Used AuthActivity (not LoginActivity which doesn't exist) for logout navigation
- Intent flags: FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK properly clears backstack
- Called requireActivity().finish() after startActivity() to close MainActivity
- LOADING state: disables logout button to prevent duplicate logout attempts
- SUCCESS state: navigates to AuthActivity and finishes current activity
- ERROR state: re-enables button and displays error Toast with message from ViewModel
- Imported Intent and AuthActivity at top of file

**Gotchas**:
- LoginActivity does NOT exist in this project - authentication flows through AuthActivity which is the login/register container
- AuthActivity hosts LoginFragment by default on launch, so logout→AuthActivity returns user to login UI
- Must call requireActivity().finish() AFTER startActivity() to properly close MainActivity
- Resource.error() message from ProfileViewModel.logout() already contains "Logout failed: " prefix, so no need for custom error string
- Error state must re-enable button - user should see disabled button only during LOADING

**Implementation details**:
- handleLogout() follows identical structure to handleSaveProfile() for consistency
- LOADING: `logoutButton.setEnabled(false)` prevents multiple logout clicks during operation
- SUCCESS: Creates Intent with FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK flags, calls startActivity() then requireActivity().finish()
- ERROR: `logoutButton.setEnabled(true)` and Toast with `resource.getMessage()` from ViewModel
- Uses requireContext() for Intent context (proper Fragment context)
- Resource<Void> because logout returns no data, just status

**For future tasks**:
- Logout now functional from Profile tab in MainActivity
- User session properly cleared via SessionManager.clearSession() in ProfileViewModel.logout()
- After logout, SessionManager.isLoggedIn() returns false (app would detect this on next launch)
- SplashActivity or MainActivity onCreate would redirect to AuthActivity if not logged in
- Navigation pattern (FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK) useful for any logout flow

**Architecture Notes**:
- ProfileViewModel.logout() follows standard pattern: LOADING → diskIO operation (SessionManager.clearSession()) → SUCCESS/ERROR
- Logout executes on diskIO thread (SessionManager uses EncryptedSharedPreferences which is IO)
- Resource wrapper allows consistent error handling across app
- Button state management follows existing patterns from edit profile and other features
- AuthActivity serves as auth flow container (has LoginFragment and RegisterFragment)


## [2026-03-23 13:45] Task: T9.2 Part 1 - AddEditBarbershopActivity.java

**What worked**:
- Intent extra EXTRA_BARBERSHOP_ID: -1L = add mode, >0 = edit mode ✓
- BarbershopRepository direct observation (no ViewModel needed for simple CRUD) ✓
- BarbershopEntity full constructor preserves rating/imageUrl/createdAt in edit mode ✓
- SessionManager.getInstance(this).getUserId() provides ownerId for new barbershops ✓
- Repository insert/update fire-and-forget (diskIO thread, no callback needed) ✓
- Double.parseDouble() with try-catch for coordinate validation ✓
- Toolbar title changes based on mode (add vs edit) ✓
- LiveData.observe(this, entity -> {...}) pattern for loading barbershop ✓

**Gotchas**:
- Must store currentBarbershop in class field for edit mode (needed in saveBarbershop()) ✓
- Latitude/longitude are Double (nullable), not double primitives - must handle null checks ✓
- String.valueOf(Double) for pre-populating coordinate TextInputEditTexts ✓
- Repository operations don't return callbacks - they're void methods on diskIO ✓
- setResult(RESULT_OK) + finish() immediately after insert/update (async operation completes background) ✓
- TextInputEditText.getText().toString().trim() required for all string inputs ✓

**Implementation details**:
- barbershopId stored as class field, checked in onCreate and saveBarbershop() ✓
- loadBarbershop() observes LiveData, stores entity in currentBarbershop, pre-populates all 5 inputs ✓
- handleSave() validates name/location required, parses coordinates, calls saveBarbershop() ✓
- saveBarbershop() constructs entity differently for ADD vs EDIT:
  - ADD mode: id=0 (auto-generated), ownerId from SessionManager, rating=0.0f, imageUrl=null, createdAt=now
  - EDIT mode: preserves id, ownerId, rating, imageUrl, createdAt from currentBarbershop
- Coordinate parsing: empty string allowed (null), invalid format shows Toast and returns early ✓
- Toolbar back button: toolbar.setNavigationOnClickListener(v -> finish()) ✓

**For future tasks**:
- Layout XML (activity_add_edit_barbershop.xml) needs:
  - Toolbar with id="toolbar"
  - 5 TextInputEditTexts: nameEditText, descriptionEditText, locationEditText, latitudeEditText, longitudeEditText
  - MaterialButton saveButton
- String resources needed for 7 keys:
  - add_barbershop_title, edit_barbershop_title, save
  - error_name_required, error_location_required, error_invalid_latitude, error_invalid_longitude
- Activity registration in AndroidManifest.xml deferred to T9.5
- Navigation from ManageBarbershopActivity FAB to AddEditBarbershopActivity deferred to T9.5

**File created**: ✓ app/src/main/java/com/trimly/ui/activity/AddEditBarbershopActivity.java
**Compilation**: ✓ Compiles without errors
**Code style**: Follows ManageBarbershopActivity patterns (toolbar setup, lifecycle, Repository observation)

## [2026-03-23 10:00] Task: T9.2 Part 2 - activity_add_edit_barbershop.xml

**What worked**:
- CoordinatorLayout + AppBarLayout + Toolbar pattern from T9.1
- NestedScrollView with layout_behavior for scroll coordination
- 5 TextInputLayouts with Material3 OutlinedBox style
- inputType variations: textCapWords (name/location), textMultiLine (description), numberDecimal|numberSigned (coordinates)
- minLines="4" for description multiline input
- gravity="top|start" for description to start text at top-left
- MaterialButton with layout_gravity="center_horizontal"

**Gotchas**:
- View IDs MUST match Java code exactly (nameEditText, not name_edit_text)
- numberDecimal alone doesn't allow negatives - need numberSigned for negative coordinates
- description needs gravity="top|start" or text starts vertically centered
- NestedScrollView (not ScrollView) required for proper CoordinatorLayout behavior

**Implementation details**:
- LinearLayout vertical orientation wraps all inputs + button
- padding="16dp" on LinearLayout for consistent margins
- marginBottom="8dp" between inputs
- marginTop="24dp" before save button for visual separation
- minWidth="200dp" on button for consistent sizing

## [2026-03-23] Task: T9.3 Part 1 - ManageServicesActivity.java

**What worked**:
- RecyclerView pattern identical to ManageBarbershopActivity (same empty state toggle, LinearLayoutManager)
- Dual-listener ServiceAdapter constructor (onClick for edit, onDelete for delete)
- Intent validation pattern: check `barbershopId == -1L`, Toast + finish() if invalid
- Toolbar back button via `setNavigationOnClickListener(v -> finish())`
- LiveData observation with Activity as lifecycle owner: `observe(this, services -> {...})`
- FAB opens AddEditServiceActivity in ADD mode (EXTRA_SERVICE_ID = -1L)
- Item click opens AddEditServiceActivity in EDIT mode (EXTRA_SERVICE_ID = service.getId())
- Delete is fire-and-forget via `repository.delete(service)` with Toast confirmation

**Gotchas**:
- None encountered. Pattern directly mirrors ManageBarbershopActivity.

**Implementation details**:
- Method structure: onCreate → setupToolbar → initViews → setupRecyclerView → loadServices
- Empty state visibility toggle matched to RecyclerView visibility
- Repository initialized in loadServices() (lazy init pattern)
- Two Intent extras needed: EXTRA_SERVICE_ID + EXTRA_BARBERSHOP_ID passed to AddEditServiceActivity

**For future tasks**:
- Part 2: activity_manage_services.xml needs: toolbar (id/toolbar), recyclerView (id/serviceRecyclerView), emptyStateTextView (id/emptyStateTextView), fabAddService (id/fabAddService)
- Part 3: ServiceAdapter needs dual listener constructor signature: (Function<Service,Void> onClick, Function<Service,Void> onDelete)
- Part 4: AddEditServiceActivity must define: EXTRA_SERVICE_ID and EXTRA_BARBERSHOP_ID
- String resources needed: manage_services, error_not_owner (from string defaults)

## 2024-03-23 Task: T9.3 Part 2 - activity_manage_services.xml

**What worked**:
- CoordinatorLayout + AppBarLayout + MaterialToolbar pattern to handle layout scaling and scrolling interactions smoothly.
- Used `FrameLayout` with layout_behavior as main container to wrap both RecyclerView and the Empty State TextView allowing visibility toggling in java logic.

**Gotchas**:
- None, straightforward implementation mimicking existing design. View IDs exactly match ManageServicesActivity references (`toolbar`, `serviceRecyclerView`, `emptyStateTextView`, `fabAddService`).

**Implementation details**:
- `com.google.android.material.appbar.MaterialToolbar` for the header
- `RecyclerView` configured to properly scroll beneath `AppBarLayout` utilizing `app:layout_behavior="@string/appbar_scrolling_view_behavior"`.
- `?attr/textAppearanceBodyLarge` for empty state message to inherit standard styling gracefully.

**For future tasks**:
- Part 3 needs ServiceAdapter.java with dual-listener constructor
- Part 6 needs string resources: manage_services, no_services_yet, add_service

## ServiceAdapter & item_service.xml (T9.3 Part 3)

### Pattern: Dual-Listener RecyclerView Adapter
- **Constructor pattern**: Accept both click + delete listeners as parameters
- **DiffUtil strategy**: 
  - `areItemsTheSame()`: Compare primary keys (ID)
  - `areContentsTheSame()`: Compare all display fields (name, description, price, duration)
- **ViewHolder binding**: Pass listeners to bind() method, set in respective listeners
- **Item interaction**: Separate listeners for item click (edit) vs. button click (delete)

### Material3 Layout Patterns
- **MaterialCardView root**: app:cardElevation="2dp", app:cardCornerRadius="8dp"
- **Theme attributes**: Use `?attr/colorPrimary`, `?attr/colorOnSurface` instead of hardcoded colors
- **Text styling**: textAppearance attributes (TitleMedium, BodyMedium, BodySmall, LabelLarge)
- **Layout weight**: Use layout_weight="1" for flexible space distribution in horizontal layouts
- **Delete button**: Use selectableItemBackgroundBorderless for ripple, ic_menu_delete drawable

### Formatting Conventions
- **Currency**: `String.format(Locale.getDefault(), "$%.2f", price)`
- **Duration**: `String.format(Locale.getDefault(), "%d min", durationMinutes)`
- Use Locale.getDefault() for user-aware formatting

### File Structure
- ServiceAdapter.java: 101 lines (compact, no unnecessary code)
- item_service.xml: 72 lines (single MaterialCardView, nested LinearLayout structure)

**T9.3 Part 5 (Service Layout)**:
- Reused the `activity_add_edit_barbershop.xml` pattern successfully for `activity_add_edit_service.xml`.
- Maintained exact view IDs required by `AddEditServiceActivity.java`.
- Substituted layout input fields according to ServiceEntity: `price` (numberDecimal) and `durationMinutes` (number).
- Kept `NestedScrollView` inside `CoordinatorLayout` to preserve structural scrolling.

**T9.3 Part 5 (Fix)**:
- Replaced incorrect `tools:context` path `ui.barbershop` with correct `ui.activity`.

## T9.3 Part 6 - String Resources (FINAL DELIVERY)

**What worked**:
- Bilingual string resources added atomically to both English and Arabic files
- All 11 required strings added with exact names matching Java code references
- Indentation maintained (5 spaces) consistent with existing strings.xml format
- Arabic translations accurate and natural (RTL-appropriate phrasing)
- xmllint validation passed for both files
- Edit tool used (not Write) - files already existed
- Preserved blank line before closing `</resources>` tag

**Strings added** (11 total):
1. `manage_services`: "Manage Services" | "إدارة الخدمات"
2. `no_services_yet`: "No services yet. Tap + to add your first service." | "لا توجد خدمات بعد. اضغط + لإضافة خدمتك الأولى."
3. `add_service`: "Add service" | "إضافة خدمة"
4. `add_service_title`: "Add Service" | "إضافة خدمة"
5. `edit_service_title`: "Edit Service" | "تعديل خدمة"
6. `price`: "Price" | "السعر"
7. `duration_minutes`: "Duration (minutes)" | "المدة (بالدقائق)"
8. `error_invalid_price`: "Please enter a valid price" | "الرجاء إدخال سعر صحيح"
9. `error_invalid_duration`: "Please enter a valid duration" | "الرجاء إدخال مدة صحيحة"
10. `error_barbershop_required`: "Barbershop is required" | "الصالون مطلوب"
11. `delete`: "Delete" | "حذف"

**Implementation details**:
- English file: 86 → 97 lines (11 new strings added)
- Arabic file: 86 → 97 lines (11 new strings added)
- Each string uses 5-space indentation to match existing format
- Append pattern: Insert after last existing string (`save`), before `</resources>` closing tag
- Both files validated with `xmllint --noout` ✓
- All 11 string names identical between EN and AR files ✓
- Used Edit tool with oldString=last existing + newString=all 11 new + closing tag

**Gotchas encountered**:
- Initial indentation mismatch (4 spaces vs 5) - corrected to match existing pattern
- Line count verification: both files correctly have 97 lines (+ 1 XML declaration = 98 total)

**Verification**:
```bash
xmllint --noout app/src/main/res/values/strings.xml app/src/main/res/values-ar/strings.xml
# ✓ Both files valid XML

grep -c '<string name=' app/src/main/res/values/strings.xml
# 89 strings total (consistent across both files)

grep 'name="manage_services"\|name="price"\|name="delete"' app/src/main/res/values*/strings.xml | wc -l
# 6 matches (3 strings × 2 files) ✓
```

**For future tasks**:
- String resources are now available for all referenced UI elements
- ManageServicesActivity, AddEditServiceActivity, item_service.xml, activity_add_edit_service.xml all reference these strings
- T9.3 is now COMPLETE with all 6 parts delivered:
  1. ManageServicesActivity.java ✓
  2. activity_manage_services.xml ✓
  3. ServiceAdapter + item_service.xml ✓
  4. AddEditServiceActivity.java ✓
  5. activity_add_edit_service.xml ✓
  6. String resources (EN + AR) ✓

**Commit**: 16be310 - "T9.3: Add 11 string resources for ManageServicesActivity and AddEditServiceActivity"


## [2026-03-23] Task: T10.1 - Create ReviewViewModel

**What worked**:
- Followed BookingViewModel pattern exactly for structure and threading
- Resource wrapper for operation status (LOADING → SUCCESS → ERROR)
- AppExecutors.diskIO() for all database operations (mandatory)
- MutableLiveData internal, exposed as immutable LiveData (proper encapsulation)
- AndroidViewModel provides Application context for Repository initialization
- postValue() on background thread, setValue() on main thread (proper threading)

**Implementation details**:
- File: app/src/main/java/com/trimly/viewmodel/ReviewViewModel.java (183 lines)
- Methods:
  - getReviews(long barbershopId): LiveData<List<ReviewEntity>>
  - submitReview(ReviewEntity): void (posts Resource<Void> to submitReviewResult)
  - deleteReview(long reviewId, long barbershopId): void (posts Resource<Void> to deleteReviewResult)
  - loadReviews(long barbershopId): void (internal helper)
- Both submitReview and deleteReview also call updateBarbershopRating() after DB operation

**Gotchas**:
- ReviewRepository.insert() and delete() already wrap diskIO execution, so ViewModel must wrap them again in another diskIO.execute() for proper Resource wrapper integration
- deleteReview requires both reviewId AND barbershopId for rating recalculation
- ReviewEntity() empty constructor used for deletion (only need to set ID)

**For T10.2-T10.6**:
- ReviewViewModel is ready for factory pattern integration (ReviewViewModelFactory.java)
- Can be used by ReviewFragment or ReviewActivity (not in this phase)
- Both operation methods (submit/delete) follow same Resource wrapper pattern for UI consistency
- Rating updates happen automatically with each review operation

## [2026-03-23] Task: T10.2-Part1 - Add getByBookingId Methods

### Summary
Added infrastructure methods to support checking if a booking has an existing review:
- **ReviewRepository.getByBookingId(bookingId)** returns `LiveData<ReviewEntity>` 
- **ReviewViewModel.getReviewByBookingId(bookingId)** returns `LiveData<ReviewEntity>`

### Implementation Pattern
Followed existing architecture exactly:
- ReviewRepository method is direct DAO passthrough (line 90-92 in ReviewRepository.java)
- ReviewViewModel method calls repository method directly (line 36-38 in ReviewViewModel.java)
- Both return single entity (not List) since unique constraint on (userId, bookingId) guarantees at most one review per booking
- No threading wrappers needed—LiveData queries execute async via Room's background thread pool

### Files Modified
1. **ReviewRepository.java** (169 lines total, +17 lines):
   - Added `getByBookingId(long bookingId)` method (lines 80-92)
   - Included JavaDoc matching existing style (lines 80-89)
   - Method delegates to reviewDao.getByBookingId() which already exists

2. **ReviewViewModel.java** (79 lines total, +4 lines):
   - Added `getReviewByBookingId(long bookingId)` method (lines 36-38)
   - Simple delegation to repository—no Resource wrapper or threading needed for read operations

### Verification
- Syntax verified via manual inspection (LSP not available for Java in this environment)
- Pattern matches existing `getReviewsByBarbershop()` and `getReviews()` methods exactly
- Ready for Part 2 (UI components in BookingsFragment)

### Why This Approach
- Part 2 will observe `getReviewByBookingId(bookingId)` in BookingsFragment
- If LiveData emits null (no review) and booking status is COMPLETED → show "Leave Review" button
- If LiveData emits ReviewEntity (review exists) → hide button
- Unique constraint on database guarantees each booking has at most one review per user

## [2026-03-23] Task: T10.2-Part2 - Add "Leave Review" Button UI

**What worked**:
- Followed cancel button pattern exactly (OnClickListener interface, visibility logic)
- Used Map<Long, Boolean> to track review existence by bookingId
- LiveData observation in Fragment, map passed to Adapter
- Material3 OutlinedButton style matching cancel button
- layout_weight="1" for horizontal button distribution

**Implementation details**:
- BookingAdapter.java: Added OnReviewClickListener, reviewExistenceMap, leaveReviewButton field
- item_booking.xml: Added leave_review_button inside horizontal LinearLayout
- BookingsFragment.java: Added ReviewViewModel, loadReviewExistence() method, button callback
- String resources: "Leave Review" (EN), "اترك تقييماً" (AR)

**Visibility logic**:
- Button shows: status == "COMPLETED" AND reviewExistenceMap.get(bookingId) == null or false
- Button hidden: status != "COMPLETED" OR reviewExistenceMap.get(bookingId) == true

**For T10.3**:
- Replace Toast with ReviewDialogFragment launch code
- Pass bookingId, barbershopId, serviceId to dialog
- Dialog will use ReviewViewModel.submitReview()
