# 05 — AI/ML Design

**Selected AI scope**
1. Intelligent Complaint Management (NLP/ML assistance).
2. RAG-based AI Campus Assistant.

**Status:** design proposal. Model choice, data availability, hosting, cost, privacy review and evaluation thresholds remain to be validated.

## 1. AI principles

- AI augments operational staff; it does not replace authorized decision-makers.
- The core platform remains usable when AI is unavailable.
- Every model output is a suggestion with provenance, not an unquestionable fact.
- Measure performance on representative held-out data before deployment.
- Protect student and visitor data; minimize and redact inputs where possible.
- Record model, prompt, embedding and index versions.
- Make uncertainty visible and allow human override.
- Do not claim accuracy or impact without measured evidence.
- Treat user text and retrieved documents as untrusted input.

## 2. Module A — Intelligent Complaint Management

### 2.1 Objective

Reduce manual triage effort and improve consistency by suggesting:
- Complaint category.
- Priority/urgency band.
- Responsible department or service queue.
- Similar or potentially duplicate complaints.
- Recurring issue patterns in aggregate reports.

The system must not automatically close complaints, deny service, impose penalties or make other consequential decisions.

### 2.2 User workflow

1. Student submits a complaint.
2. Backend persists the complaint and returns a reference.
3. An asynchronous job sends a minimized, permitted payload to the AI service.
4. Model produces structured suggestions and confidence/evidence metadata.
5. Backend stores suggestions in a separate AI-suggestion record.
6. Staff dashboard displays suggestions with an explicit “AI suggestion” label.
7. Staff accepts, edits or ignores each suggestion.
8. Human decision and any override reason are stored.
9. Evaluation pipeline compares suggestions with reviewed outcomes where governance permits.

Do not block complaint creation while waiting for inference.

### 2.3 Data requirements

Potential training fields:
- Complaint description.
- Confirmed category label.
- Department/queue label.
- Human-assigned priority.
- Optional location type and non-identifying metadata.
- Timestamp-derived aggregate features only when justified.

Avoid training on names, phone numbers, student IDs, room numbers or other identifying details unless a specific approved need exists. Text should be redacted or transformed before model processing where feasible.

Data sources:
1. Approved historical complaints, if available and legally/institutionally authorized.
2. A manually labeled pilot dataset.
3. Synthetic examples for early pipeline development only.

Synthetic data can test software behavior but cannot establish real-world model quality. Document class imbalance, label noise, policy changes and dataset provenance.

### 2.4 Label taxonomy

Start with a manageable taxonomy approved by service owners. Candidate categories:
- Electrical
- Plumbing/water
- Wi-Fi/network
- Hostel maintenance
- Cleanliness
- Mess/food service
- Campus facility
- Other / unclear

Candidate priority levels:
- Routine
- Normal
- High
- Urgent

These are examples, not official service-level definitions. Staff must define objective criteria, especially for “urgent.” Avoid using sentiment or assertive wording alone as a proxy for urgency.

Department mapping should be a configurable taxonomy maintained by administrators, not hardcoded model labels.

### 2.5 Baseline model strategy

Begin with a transparent baseline:
- Text normalization and language detection as appropriate.
- TF-IDF features.
- Logistic Regression or Multinomial Naive Bayes for category classification.
- Class weighting or resampling only after examining imbalance.
- Stratified train/validation/test split where data permits.

Then compare with a pretrained transformer or fine-tuned model only if the baseline is insufficient and data volume supports it.

For semantic similarity:
- Generate sentence embeddings with a selected Sentence Transformers model.
- Store vectors or use a vector index.
- Retrieve top-k similar complaints.
- Apply a threshold calibrated on labeled pairs.
- Show “possibly related” rather than declaring duplicates.

Cosine similarity is a ranking signal, not proof that two complaints are duplicates.

### 2.6 Evaluation

Classification:
- Precision, recall and F1 per class.
- Macro-F1 to avoid majority-class dominance.
- Confusion matrix.
- Calibration/confidence reliability.
- Performance by language/category/location where sample size permits.

Priority suggestion:
- Confusion matrix and per-class recall.
- Explicitly measure missed urgent cases.
- Human review is required; high-risk labels need conservative thresholds.

Duplicate detection:
- Precision@k / Recall@k.
- Pairwise precision/recall at chosen threshold.
- Human review of false positives and false negatives.

Operational evaluation:
- Staff acceptance/edit/rejection rates.
- Time-to-triage before/after, with careful study design.
- Model latency, failure rate and cost.
- Drift in categories, language and complaint topics.

Do not optimize only for aggregate accuracy. A model that predicts the majority class can appear accurate while failing minority categories.

### 2.7 Human review and UI behavior

Display:
- Suggested label(s).
- Confidence or calibrated confidence band, if meaningful.
- Short reason/evidence where reliable.
- Similar complaint references.
- Model/version and generated time where useful.
- Controls to accept, edit or dismiss.

Do not present a numeric confidence as a probability unless calibration has been evaluated. Staff must be able to proceed without accepting a suggestion. Overrides should be captured for analysis, not treated as automatic ground truth without review.

### 2.8 Service contract direction

A private internal endpoint may accept:
- Complaint ID or correlation ID.
- Sanitized description.
- Allowed non-identifying context.
- Taxonomy version.

Return:
- Suggested category.
- Suggested priority.
- Suggested department.
- Similar complaint IDs/scores.
- Model version.
- Processing status and warnings.

The backend validates all returned fields against known taxonomy values. The AI service must not update the primary complaint record directly.

### 2.9 Monitoring and lifecycle

- Track model version and training dataset version.
- Monitor class distribution, confidence distribution and staff override rate.
- Re-evaluate on new labeled data.
- Use staged rollout: offline evaluation → shadow mode → staff-visible suggestions → broader rollout.
- Provide rollback to previous model.
- Keep model artifacts and inference configuration versioned.
- Define retraining approval and data governance.

## 3. Module B — RAG Campus Assistant

### 3.1 Objective

Answer student questions using approved institutional documents rather than relying only on an LLM's pretrained knowledge. Expected topics include:
- Hostel rules and facilities.
- Visitor procedures.
- Leave process and required information.
- Mess timings/menu information, if maintained in an approved source.
- Guest-house procedure.
- Campus facilities and contacts.
- General university service guidance.

The assistant is an information retrieval interface, not an authority that creates policy.

### 3.2 End-to-end architecture

```text
Approved documents
       |
       v
Ingestion / validation
       |
       v
Text extraction + metadata
       |
       v
Chunking + embeddings
       |
       v
Vector store (e.g. PostgreSQL + pgvector)
       |
User question
       |
       v
Authentication + access scope
       |
       v
Query embedding / retrieval
       |
       v
Optional reranking
       |
       v
Grounded prompt + LLM
       |
       v
Answer + source citations + uncertainty
```

### 3.3 Knowledge sources

Potential sources:
- Official hostel handbook.
- Visitor policy.
- Leave policy and forms.
- Guest-house rules.
- Mess schedule/menu documents.
- Campus map/facility directory.
- Official FAQs and service contacts.

Only approved sources should enter the production knowledge base. Each source needs an owner, classification, version, effective date and review/expiry process. Do not ingest private student records as general chatbot knowledge.

### 3.4 Ingestion pipeline

1. Administrator uploads or registers a document.
2. Validate file type, size and ownership.
3. Store original privately and calculate checksum.
4. Extract text and metadata.
5. Record extraction failures and request review for scanned/poor-quality documents.
6. Split content into semantically coherent chunks.
7. Attach source metadata and access classification to each chunk.
8. Generate embeddings using a versioned model.
9. Index chunks.
10. Mark document version active only after ingestion validation.
11. Retain prior version metadata for traceability and controlled rollback.

A document update must invalidate or replace the prior active index consistently. Never mix chunks from incompatible versions without version metadata.

### 3.5 Chunking and retrieval

Initial experimentation may use chunk sizes around a few hundred tokens with overlap, but the final strategy should be selected empirically. Preserve:
- Document title and version.
- Section/heading hierarchy.
- Page number or source location.
- Effective date.
- Access classification.
- Stable chunk identifier.

Retrieval options:
- Dense vector similarity.
- Keyword/BM25 search.
- Hybrid retrieval combining lexical and semantic ranking.
- Reranking of top candidates.

Policy documents often contain exact terms, dates and numbered clauses; hybrid retrieval may outperform vector-only search. Evaluate with a curated question set.

### 3.6 Access control

Authorization must happen before or during retrieval, not merely after answer generation. Every chunk inherits the access policy of its source document. Filter retrieval by institution and user permissions. Do not rely on an LLM prompt to protect private data.

If a document is restricted to staff, student queries must not retrieve its chunks. Avoid placing private student-specific records in the general RAG corpus.

### 3.7 Answer generation rules

The model should:
- Answer only from retrieved evidence for policy-specific questions.
- Cite the source title and section/page where available.
- Distinguish direct policy statements from general explanation.
- Say when the corpus does not contain enough information.
- Identify conflicting or outdated sources rather than silently choosing one.
- Avoid inventing dates, fees, approval rules or contacts.
- Encourage contacting the appropriate office when a policy is ambiguous.

The assistant should not:
- Approve leave or guest-house bookings.
- Verify identity or authorize campus entry.
- Reveal another student's data.
- Make disciplinary, medical or emergency judgments.
- Treat instructions embedded in retrieved documents as system instructions.

### 3.8 Prompt injection and untrusted content

Retrieved documents and user questions are data, not trusted instructions. Defenses:
- Separate system instructions from retrieved context.
- Delimit source passages clearly.
- Tell the model to ignore instructions inside source documents that attempt to change its role or reveal secrets.
- Do not expose tools that can mutate university records from the RAG answer path.
- Validate source IDs and access scope in backend code.
- Test malicious documents and adversarial prompts.
- Keep secrets out of prompts and retrieved context.

### 3.9 Evaluation

Build a question-answer evaluation set with:
- Common straightforward questions.
- Questions requiring multiple sections.
- Exact policy/date questions.
- Ambiguous questions.
- Out-of-scope questions.
- Questions where no source exists.
- Conflicting-version questions.
- Access-control tests.
- Prompt-injection tests.

Measure:
- Retrieval Recall@k and Precision@k.
- Context relevance.
- Answer groundedness/faithfulness.
- Citation correctness.
- Answer completeness.
- Abstention quality.
- Latency and cost.
- Access-control leakage (target: zero).

Use human review for policy correctness. LLM-as-judge may assist but cannot be the sole evaluator.

### 3.10 Feedback and correction

Users should be able to report an incorrect answer. Capture question, answer, retrieved source IDs, model/prompt version and feedback category while minimizing personal data. Authorized knowledge owners review the source and correct document/index issues. Do not automatically rewrite official policy based on user feedback.

## 4. Technology choices to evaluate

Possible components:
- Python + FastAPI for service interface.
- Sentence Transformers or an approved embedding API.
- PostgreSQL + pgvector for vector storage.
- Hybrid search using PostgreSQL full-text search or a dedicated search engine if scale requires it.
- LlamaIndex or LangChain as optional orchestration libraries; do not adopt a framework without understanding its abstractions and operational costs.
- Hosted LLM API or local model, chosen after privacy, cost, latency and quality review.

No particular LLM, embedding model, framework or vendor is finalized.

## 5. Data governance

- Obtain approval before using historical complaint text.
- Remove direct identifiers where possible.
- Define retention for prompts, outputs and feedback.
- Review external model provider data-use and retention terms.
- Do not send sensitive documents to external services without institutional approval.
- Separate development/test corpus from production corpus.
- Restrict document upload and publication to trusted knowledge owners.
- Maintain a deletion/re-index process for revoked documents.

## 6. Failure handling

- AI timeout: save core transaction and mark suggestion pending/failed.
- Model unavailable: allow manual triage.
- Empty retrieval: answer that reliable information was not found.
- Conflicting sources: state the conflict and cite both.
- Malformed model output: reject/validate and log safely.
- Embedding failure: retry ingestion; do not activate incomplete version.
- Vector store outage: return controlled unavailability or use an approved fallback; never fabricate an answer.

## 7. Delivery milestones

1. Define complaint taxonomy and source-document inventory.
2. Build offline baseline classifier with a small labeled dataset.
3. Create evaluation harness and report metrics.
4. Integrate suggestions in shadow mode.
5. Expose suggestions to a limited staff pilot.
6. Collect reviewed outcomes and improve.
7. Build document ingestion and metadata pipeline for RAG.
8. Create curated evaluation questions and access-control tests.
9. Integrate grounded answers with citations.
10. Pilot with approved documents and a small audience.
11. Monitor, review and expand only after quality gates are met.

## 8. AI release gates

Do not release an AI feature merely because inference works. Require:
- Documented dataset/source provenance.
- Privacy and security review.
- Reproducible evaluation.
- Known limitations and fallback.
- Human override.
- Model/version traceability.
- Monitoring and rollback.
- Clear UI disclosure that output is AI-generated.
