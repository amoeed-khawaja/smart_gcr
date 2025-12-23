# SmartGRC Backend – Local Changes Log

This file documents code changes made during local setup and debugging, with file paths and exact edits.

---

## 2025-12-23 – Fix role seeding (`roles.code` NOT NULL error)

**Problem observed**

- On application startup, the `UserDataSeeder` failed while inserting default roles with:
  - `SQLIntegrityConstraintViolationException: Column 'code' cannot be null` on table `roles`.
- Cause: the `Role` entity has a non-null/unique `code` column, but the seeder was not setting `code` when creating new roles; only `name`, `description`, and `permissions` were set.

**File changed**

- `code/SmartGRC-Backend-App/src/main/java/com/smartgrc/backend/app/init/UserDataSeeder.java`

**Method affected**

- `private Role createRole(String name, String desc, Set<Permission> perms)`

**Old implementation (simplified)**

```java
private Role createRole(String name, String desc, Set<Permission> perms) {
    return roleRepository.findByName(name)
            .orElseGet(() -> {
                Role r = new Role();
                r.setName(name);
                r.setDescription(desc);
                r.setPermissions(perms);
                return roleRepository.save(r);
            });
}
```

**New implementation**

```java
private Role createRole(String name, String desc, Set<Permission> perms) {
    return roleRepository.findByName(name)
            .orElseGet(() -> {
                Role r = new Role();
                // Use the role name as a stable, non-null code for DB constraint
                r.setCode(name);
                r.setName(name);
                r.setDescription(desc);
                r.setPermissions(perms);
                return roleRepository.save(r);
            });
}
```

**Effect of the change**

- Ensures every newly seeded role has a non-null `code` value, satisfying the `NOT NULL` + `UNIQUE` constraint on `roles.code`.
- Allows `UserDataSeeder` to complete successfully on a clean `smartgrc_db` database.
- No changes were made to the database schema or other backend classes; only seeding logic was corrected.

## 2025-12-23 – Ensure MapStruct mappers are generated (PolicyCategoryMapper bean missing)

**Problem observed**

- Application startup failed with `No qualifying bean of type 'PolicyCategoryMapper'` because MapStruct implementation was not generated.
- Cause: the Maven compiler annotationProcessorPaths entry for Lombok lacked a version, preventing annotation processing (and thus MapStruct codegen) from running.

**File changed**

- `code/SmartGRC-Backend-App/pom.xml`

**What was added**

- In `<build><plugins><plugin><annotationProcessorPaths>`, set Lombok version explicitly:
  ```xml
  <path>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok</artifactId>
      <version>1.18.32</version>
  </path>
  <path>
      <groupId>org.mapstruct</groupId>
      <artifactId>mapstruct-processor</artifactId>
      <version>1.6.2</version>
  </path>
  ```

**Effect of the change**

- Restores annotation processing for Lombok and MapStruct during Maven builds.
- Generates the MapStruct Spring bean implementations (e.g., `PolicyCategoryMapperImpl`), satisfying the missing-bean dependency at startup.
