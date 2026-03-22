# Repository Pattern Learnings

## ProfileRepository Implementation

### Pattern Structure
- All repositories follow MVVM repository pattern as single source of truth
- Application parameter injected in constructor (prevents memory leaks)
- Initializes: AppDatabase instance, DAO, and AppExecutors
- Three key components: `profileDao`, `db`, `executors`

### Required Methods
- **getProfileByUserId(long userId): LiveData<ProfileEntity>** - Query returns LiveData (Room handles async on background)
- **update(ProfileEntity profile): void** - Blocking operation on diskIO() executor thread

### Method Implementation Details
1. **Query methods (get*)**: Return LiveData directly from DAO - Room executes on background thread pool automatically
2. **Write methods (insert/update/delete)**: Wrap DAO call in `executors.diskIO().execute(() -> { ... })`
   - Prevents blocking main thread
   - Returns void (fire-and-forget pattern)

### JavaDoc Pattern (essential, not verbose)
- Class-level: Documents MVVM pattern, threading model, key responsibilities
- Method-level: @param, @return, threading details (LiveData async vs diskIO thread)
- Includes @see references for related classes

### Thread Safety Guarantees
- All write operations execute on diskIO() background thread
- All query operations return LiveData which Room executes on background thread
- No manual observer threading needed - Room handles it

### Pattern Consistency
- Follows same structure as BarbershopRepository, UserRepository
- File location: `app/src/main/java/com/trimly/data/repository/`
- Package: `com.trimly.data.repository`
