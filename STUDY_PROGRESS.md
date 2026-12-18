# Java & Spring Boot Code Terminology — Study Progress

Track progress across the 6 MVC parts of `post-api_proj`. A Part is only marked **Completed** after passing its terminology test.

| Part | File(s) | Key Terms | Learning Status | Test Passed |
| :--- | :--- | :--- | :--- | :--- |
| **Part 1** | `Post.java` (Model / Entity) | `package`, `class`, `private`, `Integer` vs `int`, `String`, constructor, `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `GenerationType.IDENTITY`, `@Getter`, `@Setter`, `@NoArgsConstructor` | Paused (Building Feature) | No |
| **Part 2** | `CreatePostRequest.java`, `UpdatePostRequest.java` (DTOs) | `record`, `@NotBlank`, `@Size` | Not Started | No |
| **Part 3** | `PostRepository.java` (Repository) | `interface`, `extends`, `JpaRepository<Post, Integer>` | Not Started | No |
| **Part 4** | `PostService.java` (Service) | `@Service`, `@RequiredArgsConstructor`, `private final`, `List<Post>`, `void` vs return type, `() -> ...`, `try / catch`, `ResponseStatusException`, `HttpStatus`, `MultipartFile`, `Path`, `Files`, `UUID` | Not Started | No |
| **Part 5** | `PostController.java` (Controller) | `@RestController`, `@CrossOrigin`, `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@ResponseStatus`, `@PathVariable`, `@RequestBody`, `@RequestParam`, `@Valid` | Not Started | No |
| **Part 6** | `GlobalExceptionHandler.java`, `WebConfig.java` (Errors & Config) | `@RestControllerAdvice`, `@ExceptionHandler`, `ResponseEntity`, `Map`, `LinkedHashMap`, `for` loop, `@Configuration`, `implements`, `@Override` | Not Started | No |
