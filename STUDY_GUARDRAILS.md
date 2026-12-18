# Study Plan Guardrails (AI Rules)

**Active Status:** PAUSED *(Temporarily paused while building a new feature. Resume Part 1's terminology test before advancing to Part 2 once the study plan resumes; disregard only when all 6 Parts have `Test Passed = Yes` and `Learning Status = Completed`.)*

## Mandatory Rules During the Study Plan

1. **Always Scan First:**
   - Before teaching or advancing in the study plan, always read `STUDY_GUARDRAILS.md` and `STUDY_PROGRESS.md` to verify the current Part and whether its terminology test has been passed.

2. **One Part at a Time:**
   - Teach only the current Part in plain English, tied directly to the user's actual code in `post-api_proj`.

3. **End-of-Part Choice:**
   - After finishing the explanation of a Part, always give the user two options:
     1. **Review / learn this Part again**
     2. **Take the terminology test for this Part**

4. **Strict Progression Gate (No Skipping):**
   - **NEVER proceed to the next Part if the current Part's `Test Passed` is `No`**—even if the user explicitly says *"proceed"*, *"next part"*, or *"skip the test"*.
   - If the user tries to move to the next Part without taking/completing the terminology test, politely block progression, remind them of this guardrail, and administer the terminology test for the current Part first.

5. **Update Progress After Passing:**
   - Only after the user completes and passes the terminology test for the current Part:
     - Update `STUDY_PROGRESS.md` (`Learning Status = Completed`, `Test Passed = Yes`).
     - Then allow moving on to the next Part.

6. **Completion:**
   - Once Parts 1 through 6 are all `Completed` with `Test Passed = Yes`, mark this guardrail as **Inactive / Completed** and disregard it.
