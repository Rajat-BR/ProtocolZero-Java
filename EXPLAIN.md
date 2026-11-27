# How to explain this code in 60 seconds

**The one-liner:** "ProtocolZero is a small Spring Boot API that takes a failed
CI/CD log, asks an AI model to analyse it in one call, and returns a structured
JSON diagnosis to the React UI."

**The four files that matter:**

1. `controller/DiagnosisController.java` — the front door. `@GetMapping("/")` is
   the health check; `@PostMapping("/analyze")` receives `{"log": "..."}` and
   returns a `DiagnosisResult`. `@CrossOrigin` lets the React app on port 3000
   call it.
2. `dto/LogInput.java` and `dto/DiagnosisResult.java` — "records": one-line Java
   classes that define the request and response shapes. No getters to write.
3. `service/DiagnosisService.java` — the brain. It checks the log is not empty,
   trims it to 8,000 characters, fills a prompt template, calls the client,
   parses the reply with Jackson, forces the values into the right types, and
   measures how long it took.
4. `client/OpenRouterClient.java` — the only code that talks to the internet. It
   sends one HTTP POST to OpenRouter with the API key from the environment and a
   60-second timeout.

**The three things to say if asked:**

- "It is stateless — every request is independent. No database is needed."
- "The UI shows four logical steps, but the AI is called once. That was a
  deliberate speed optimisation."
- "Spring injects the service into the controller and the client into the
  service, so each class only does one job."

**Words you can skip:** Jackson, dependency injection, CORS — use them only if
someone asks how something works under the hood.
