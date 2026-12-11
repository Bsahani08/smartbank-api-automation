
const fs = require("fs");
const path = require("path");

const inputFile = path.join(
  __dirname,
  "../target/cucumber-reports/cucumber.json"
);

const outputDir = path.join(
  __dirname,
  "../target/cucumber-reports"
);

const outputFile = path.join(
  outputDir,
  "smartbank-test-report.html"
);

function escapeHtml(value = "") {
  return String(value).replace(/[&<>"']/g, (char) => ({
    "&": "&amp;",
    "<": "&lt;",
    ">": "&gt;",
    '"': "&quot;",
    "'": "&#39;"
  })[char]);
}

if (!fs.existsSync(inputFile)) {
  console.error("Cucumber JSON report not found:", inputFile);
  process.exit(1);
}

const features = JSON.parse(fs.readFileSync(inputFile, "utf8"));

const scenarios = [];

for (const feature of features) {
  for (const element of feature.elements || []) {
    if (element.type !== "scenario" && element.type !== "scenario_outline") {
      continue;
    }

    const steps = (element.steps || []).map((step) => ({
      name: `${step.keyword || ""}${step.name || ""}`.trim(),
      status: step.result?.status || "unknown",
      duration: Number(step.result?.duration || 0)
    }));

    const hooks = [
      ...(element.before || []),
      ...(element.after || [])
    ];

    const allStatuses = [
      ...steps.map((step) => step.status),
      ...hooks.map((hook) => hook.result?.status || "unknown")
    ];

    let status = "PASSED";

    if (allStatuses.includes("failed")) {
      status = "FAILED";
    } else if (
      allStatuses.some((value) =>
        ["skipped", "undefined", "pending", "unknown"].includes(value)
      )
    ) {
      status = "SKIPPED";
    }

    const durationNs =
      steps.reduce((sum, step) => sum + step.duration, 0) +
      hooks.reduce(
        (sum, hook) => sum + Number(hook.result?.duration || 0),
        0
      );

    scenarios.push({
      feature: feature.name || "Unnamed feature",
      name: element.name || "Unnamed scenario",
      status,
      steps,
      durationMs: durationNs / 1_000_000,
      tags: (element.tags || []).map((tag) => tag.name)
    });
  }
}

const total = scenarios.length;
const passed = scenarios.filter((s) => s.status === "PASSED").length;
const failed = scenarios.filter((s) => s.status === "FAILED").length;
const skipped = scenarios.filter((s) => s.status === "SKIPPED").length;
const passRate = total ? ((passed / total) * 100).toFixed(1) : "0.0";
const totalDuration = scenarios.reduce((sum, s) => sum + s.durationMs, 0);

const featureNames = [...new Set(scenarios.map((s) => s.feature))];

const featureRows = featureNames.map((name) => {
  const items = scenarios.filter((s) => s.feature === name);
  const featurePassed = items.filter((s) => s.status === "PASSED").length;
  const featureFailed = items.filter((s) => s.status === "FAILED").length;
  const featureSkipped = items.filter((s) => s.status === "SKIPPED").length;

  return `
    <tr>
      <td>${escapeHtml(name)}</td>
      <td>${items.length}</td>
      <td class="passed">${featurePassed}</td>
      <td class="failed">${featureFailed}</td>
      <td class="skipped">${featureSkipped}</td>
    </tr>
  `;
}).join("");

const scenarioRows = scenarios.map((scenario, index) => {
  const stepRows = scenario.steps.map((step) => `
    <div class="step-row">
      <span class="step-status ${escapeHtml(step.status)}">
        ${escapeHtml(step.status.toUpperCase())}
      </span>
      <span>${escapeHtml(step.name)}</span>
    </div>
  `).join("");

  return `
    <tr>
      <td>${index + 1}</td>
      <td>
        <strong>${escapeHtml(scenario.name)}</strong>
        <div class="muted">${escapeHtml(scenario.feature)}</div>
        <details>
          <summary>View ${scenario.steps.length} steps</summary>
          <div class="step-list">${stepRows || "No steps recorded."}</div>
        </details>
      </td>
      <td><span class="status ${scenario.status.toLowerCase()}">${scenario.status}</span></td>
      <td>${scenario.durationMs.toFixed(2)} ms</td>
      <td>${escapeHtml(scenario.tags.join(", ") || "—")}</td>
    </tr>
  `;
}).join("");

const generatedAt = new Date().toLocaleString();

const html = `<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>SmartBank | QA Execution Report</title>
<style>
  :root {
    --navy: #14243a;
    --blue: #245b91;
    --green: #21845b;
    --red: #b83c42;
    --amber: #a66a16;
    --ink: #253449;
    --muted: #718096;
    --line: #e4e9ef;
    --surface: #f5f7fa;
  }

  * { box-sizing: border-box; }

  body {
    margin: 0;
    background: var(--surface);
    color: var(--ink);
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
    font-size: 14px;
  }

  .container {
    max-width: 1180px;
    margin: 36px auto;
    padding: 0 24px;
  }

  .header {
    background: var(--navy);
    color: white;
    padding: 30px 34px;
    border-radius: 12px;
  }

  .eyebrow {
    color: #b9cbe0;
    font-size: 11px;
    letter-spacing: 1.8px;
    text-transform: uppercase;
    font-weight: 700;
  }

  h1 { margin: 10px 0 8px; font-size: 29px; }
  .subtitle { color: #d2dce8; }

  .meta {
    display: flex;
    flex-wrap: wrap;
    gap: 24px;
    margin-top: 22px;
    color: #d2dce8;
    font-size: 12px;
  }

  .section-title {
    margin: 30px 0 14px;
    font-size: 17px;
    color: var(--navy);
  }

  .metrics {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 14px;
  }

  .metric, .panel {
    background: white;
    border: 1px solid var(--line);
    border-radius: 10px;
    padding: 20px;
  }

  .metric-label {
    color: var(--muted);
    font-size: 12px;
    font-weight: 600;
  }

  .metric-value {
    margin-top: 9px;
    font-size: 29px;
    font-weight: 700;
    color: var(--navy);
  }

  .metric-note {
    margin-top: 5px;
    color: var(--muted);
    font-size: 11px;
  }

  .passed { color: var(--green); }
  .failed { color: var(--red); }
  .skipped { color: var(--amber); }

  .panel { margin-top: 14px; overflow-x: auto; }

  table {
    width: 100%;
    border-collapse: collapse;
    text-align: left;
  }

  th {
    background: #f7f9fb;
    color: #526176;
    font-size: 11px;
    text-transform: uppercase;
    letter-spacing: .5px;
  }

  th, td {
    padding: 13px 12px;
    border-bottom: 1px solid var(--line);
    vertical-align: top;
  }

  tbody tr:last-child td { border-bottom: 0; }

  .status {
    display: inline-block;
    padding: 5px 9px;
    border-radius: 4px;
    font-size: 10px;
    font-weight: 800;
    letter-spacing: .4px;
  }

  .status.passed {
    background: #e7f4ed;
    color: var(--green);
  }

  .status.failed {
    background: #fae9e9;
    color: var(--red);
  }

  .status.skipped {
    background: #fff3df;
    color: var(--amber);
  }

  .muted {
    margin-top: 5px;
    color: var(--muted);
    font-size: 11px;
  }

  details { margin-top: 10px; }
  summary {
    color: var(--blue);
    cursor: pointer;
    font-size: 11px;
    font-weight: 600;
  }

  .step-list {
    margin-top: 10px;
    padding: 10px;
    background: #f7f9fb;
    border-radius: 6px;
  }

  .step-row {
    display: flex;
    gap: 10px;
    padding: 7px 0;
    border-bottom: 1px solid var(--line);
    font-size: 12px;
  }

  .step-row:last-child { border-bottom: 0; }

  .step-status {
    min-width: 65px;
    font-size: 10px;
    font-weight: 800;
  }

  .step-status.passed { color: var(--green); }
  .step-status.failed { color: var(--red); }
  .step-status.skipped { color: var(--amber); }

  .coverage {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 14px;
  }

  .coverage h3 {
    margin: 0 0 9px;
    color: var(--navy);
    font-size: 14px;
  }

  .coverage p {
    margin: 0;
    color: var(--muted);
    line-height: 1.6;
    font-size: 12px;
  }

  .footer {
    margin: 24px 0;
    color: var(--muted);
    text-align: center;
    font-size: 11px;
  }

  @media (max-width: 700px) {
    .metrics { grid-template-columns: repeat(2, 1fr); }
    .coverage { grid-template-columns: 1fr; }
    .container { padding: 0 12px; margin: 16px auto; }
    .header { padding: 24px; }
    h1 { font-size: 23px; }
  }

  @media print {
    body { background: white; }
    .container { max-width: none; margin: 0; padding: 0; }
    .header { print-color-adjust: exact; -webkit-print-color-adjust: exact; }
    .metric, .panel { break-inside: avoid; }
    details:not([open]) > *:not(summary) { display: block; }
    summary { display: none; }
  }
</style>
</head>
<body>
<main class="container">
  <header class="header">
    <div class="eyebrow">Quality Engineering · Test Execution</div>
    <h1>SmartBank QA Execution Report</h1>
    <div class="subtitle">Banking Payment API — Automated test results and scenario-level evidence</div>
    <div class="meta">
      <span>Generated: ${escapeHtml(generatedAt)}</span>
      <span>Framework: Java · Rest Assured · Cucumber</span>
      <span>Execution: Maven</span>
    </div>
  </header>

  <h2 class="section-title">Execution Summary</h2>
  <section class="metrics">
    <div class="metric">
      <div class="metric-label">Total Scenarios</div>
      <div class="metric-value">${total}</div>
      <div class="metric-note">Scenarios read from Cucumber JSON</div>
    </div>
    <div class="metric">
      <div class="metric-label">Passed</div>
      <div class="metric-value passed">${passed}</div>
      <div class="metric-note">Successful scenario executions</div>
    </div>
    <div class="metric">
      <div class="metric-label">Failed</div>
      <div class="metric-value failed">${failed}</div>
      <div class="metric-note">Scenarios with failed results</div>
    </div>
    <div class="metric">
      <div class="metric-label">Pass Rate</div>
      <div class="metric-value">${passRate}%</div>
      <div class="metric-note">${skipped} skipped or incomplete</div>
    </div>
  </section>

  <h2 class="section-title">Feature-wise Breakdown</h2>
  <section class="panel">
    <table>
      <thead><tr>
        <th>Feature</th><th>Total</th><th>Passed</th><th>Failed</th><th>Skipped</th>
      </tr></thead>
      <tbody>${featureRows || '<tr><td colspan="5">No scenarios found in the report.</td></tr>'}</tbody>
    </table>
  </section>

  <h2 class="section-title">Scenario Execution Details</h2>
  <section class="panel">
    <table>
      <thead><tr>
        <th>#</th><th>Scenario and Steps</th><th>Result</th><th>Duration</th><th>Tags</th>
      </tr></thead>
      <tbody>${scenarioRows || '<tr><td colspan="5">No scenarios found.</td></tr>'}</tbody>
    </table>
  </section>

  <h2 class="section-title">Test Scope and Environment</h2>
  <section class="coverage">
    <div class="panel">
      <h3>API Test Coverage</h3>
      <p>Payment success responses, transaction limits, invalid amounts, duplicate payments, authentication failures, missing account details, and boundary-value scenarios.</p>
    </div>
    <div class="panel">
      <h3>Test Data and Database</h3>
      <p>WireMock simulates the payment API. H2 is an in-memory test database used by the framework for transaction-record validation. This is not a connection to a production banking system.</p>
    </div>
    <div class="panel">
      <h3>Execution Technology</h3>
      <p>Java 17, Maven, Rest Assured, Cucumber, JUnit, WireMock, JDBC, and H2.</p>
    </div>
    <div class="panel">
      <h3>Execution Timing</h3>
      <p>Total recorded scenario step and hook duration: ${totalDuration.toFixed(2)} ms. Duration is calculated from the Cucumber JSON execution results.</p>
    </div>
  </section>

  <div class="footer">
    SmartBank QA Automation Framework · Report generated from local Cucumber execution data
  </div>
</main>
</body>
</html>`;

fs.mkdirSync(outputDir, { recursive: true });
fs.writeFileSync(outputFile, html, "utf8");

console.log("SmartBank custom QA report generated.");
console.log(`Total scenarios: ${total}`);
console.log(`Passed: ${passed} | Failed: ${failed} | Skipped: ${skipped}`);
console.log(`Pass rate: ${passRate}%`);
console.log(`Report saved to: ${outputFile}`);
