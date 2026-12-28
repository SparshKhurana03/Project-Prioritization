import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getProject, getProjectActivity, updateTaskStatus } from '../api/projects.js';
import { PriorityBadge, StatusBadge } from '../components/Badges.jsx';
import ErrorBanner from '../components/ErrorBanner.jsx';
import ProgressBar from '../components/ProgressBar.jsx';
import ActionPanel from '../components/workflow/ActionPanel.jsx';
import { useReferenceData } from '../hooks/useReferenceData.js';
import { useAuth } from '../auth/AuthContext.jsx';
import { fmtDate, fmtInr, fmtInstant, fmtPct, label } from '../format.js';

export default function ProjectDetailPage() {
  const { id } = useParams();
  const { data: ref } = useReferenceData();
  const { hasRole } = useAuth();
  const [project, setProject] = useState(null);
  const [activity, setActivity] = useState([]);
  const [loadError, setLoadError] = useState(null);
  const [actionError, setActionError] = useState(null);
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    setProject(null);
    setActivity([]);
    setLoadError(null);
    getProject(id).then(setProject).catch(setLoadError);
  }, [id]);

  useEffect(() => {
    if (!project) return;
    getProjectActivity(id).then(setActivity).catch(() => setActivity([]));
  }, [id, project]);

  /** Runs a workflow call, replaces the project with the server's response, reports errors. */
  const run = useCallback(async (call) => {
    setBusy(true);
    setActionError(null);
    try {
      setProject(await call());
      return true;
    } catch (e) {
      setActionError(e);
      return false;
    } finally {
      setBusy(false);
    }
  }, []);

  if (loadError) return <ErrorBanner error={loadError} />;
  if (!project) return <p className="muted">Loading…</p>;

  const card = project.scoreCard;
  const allowed = new Set(project.allowedActions ?? []);

  return (
    <div className="detail">
      <Link to="/" className="back">← All projects</Link>
      <div className="detail-head">
        <div>
          <h1>{project.requirementsSummary}</h1>
          <p className="muted">
            {label(project.requestType)} · {project.businessUnit} · {project.department} · requested by {project.requesterName}
          </p>
        </div>
        <div className="head-badges">
          <StatusBadge status={project.status} />
          <PriorityBadge band={card?.band} />
        </div>
      </div>

      <ErrorBanner error={actionError} />

      <section>
        <h2>Next step</h2>
        <ActionPanel project={project} busy={busy} run={run} />
      </section>

      <div className="two-col">
        <section className="card">
          <h2>Request</h2>
          <dl>
            <dt>Required for</dt><dd>{label(project.requiredFor)}</dd>
            <dt>Required by</dt><dd>{fmtDate(project.requiredBy)}</dd>
            <dt>Sponsor</dt><dd>{project.sponsor.name} ({label(project.sponsor.type)})</dd>
            <dt>Expected benefits</dt><dd>{project.benefits.map(label).join(', ')}</dd>
            <dt>Created</dt><dd>{fmtInstant(project.createdAt)}</dd>
            <dt>Submitted</dt><dd>{fmtInstant(project.submittedAt)}</dd>
          </dl>
        </section>

        <section className="card">
          <h2>Assessment and score</h2>
          {project.assessment ? (
            <dl>
              <dt>Scope</dt><dd>{project.assessment.summary}</dd>
              <dt>Feasibility</dt><dd>{project.assessment.feasibilityScore} / 5</dd>
              <dt>Hours saved / yr</dt><dd>{project.assessment.businessValue.annualHoursSaved}</dd>
              <dt>Cost saved / yr</dt><dd>{fmtInr(project.assessment.businessValue.annualCostSavedInr)}</dd>
              <dt>Effort</dt><dd>{project.assessment.daysNeeded} days</dd>
              <dt>Implementation cost</dt><dd>{fmtInr(project.assessment.costOfImplementation)}</dd>
              <dt>Evaluator</dt><dd>{project.assessment.evaluator}</dd>
            </dl>
          ) : <p className="muted">No assessment yet.</p>}
          {card && (
            <div className="score">
              <span className="score-value">{fmtPct(card.percentage)}</span>
              <span className="muted">
                BI {card.scores.businessImpact} · SA {card.scores.strategicAlignment} · UC {card.scores.urgencyCompliance} ·
                DR {card.scores.dataReadiness} · FS {card.scores.feasibilitySkills} · RS {card.scores.reuseScale} — by {card.evaluator}
              </span>
            </div>
          )}
        </section>
      </div>

      {project.decisions.length > 0 && (
        <section className="card">
          <h2>Decisions</h2>
          <ul className="plain">
            {project.decisions.map((d, i) => (
              <li key={i}><strong>{label(d.decision)}</strong> by {d.decidedBy} on {fmtInstant(d.decidedAt)}{d.comment && ` — “${d.comment}”`}</li>
            ))}
          </ul>
        </section>
      )}

      {(project.tasks.length > 0 || project.requirementsDocument) && (
        <section className="card">
          <h2>Execution</h2>
          {project.pickedBy && <p>Picked by {project.pickedBy} on {fmtInstant(project.pickedAt)}</p>}
          {project.requirementsDocument && (
            <p>BRD: <strong>{project.requirementsDocument.fileName}</strong> v{project.requirementsDocument.version} ({project.requirementsDocument.location}), approved by {project.requirementsDocument.approvedBy}</p>
          )}
          <ProgressBar value={project.progressPercentage} />
          <table className="table">
            <thead><tr><th>Task</th><th>Estimate</th><th>Due</th><th>Status</th><th>Completed</th></tr></thead>
            <tbody>
              {project.tasks.map((t) => (
                <tr key={t.id}>
                  <td>{t.title}{t.details && <div className="muted small">{t.details}</div>}</td>
                  <td>{t.estimatedDays} d</td>
                  <td>{fmtDate(t.dueDate)}</td>
                  <td>
                    {allowed.has('updateTaskStatus') && hasRole('IT_BA_LEAD') ? (
                      <select aria-label={`Status of ${t.title}`} value={t.status} disabled={busy}
                              onChange={(e) => run(() => updateTaskStatus(project.id, t.id, e.target.value))}>
                        {(ref?.taskStatuses ?? ['TODO', 'IN_PROGRESS', 'DONE']).map((s) => <option key={s} value={s}>{label(s)}</option>)}
                      </select>
                    ) : label(t.status)}
                  </td>
                  <td>{fmtInstant(t.completedAt)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </section>
      )}

      {project.feedback && (
        <section className="card">
          <h2>Feedback</h2>
          <dl>
            <dt>Time saved</dt><dd>{project.feedback.actualTimeSavedHours} h</dd>
            <dt>Cost saved</dt><dd>{fmtInr(project.feedback.actualCostSavedInr)}</dd>
            <dt>Users</dt><dd>{project.feedback.numberOfUsers}</dd>
            <dt>Adoption</dt><dd>{fmtPct(project.feedback.adoptionPercentage)}</dd>
            {project.feedback.comment && (<><dt>Comment</dt><dd>{project.feedback.comment}</dd></>)}
          </dl>
        </section>
      )}

      <section className="card">
        <h2>Audit Log &amp; History</h2>
        {activity.length > 0 ? (
          <ol className="timeline">
            {activity.map((ev) => (
              <li key={ev.id}>
                <span className="muted">{fmtInstant(ev.occurredAt)}</span>{' '}
                <strong>{label(ev.eventType)}</strong>{' '}
                <span className="muted">by {ev.actor}</span>{' '}
                {ev.fromStatus && ev.fromStatus !== ev.toStatus ? (
                  <>
                    <StatusBadge status={ev.fromStatus} /> → <StatusBadge status={ev.toStatus} />
                  </>
                ) : (
                  <StatusBadge status={ev.toStatus} />
                )}
                {ev.details && <div className="muted small">{ev.details}</div>}
              </li>
            ))}
          </ol>
        ) : (
          <ol className="timeline">
            {project.history.map((h, i) => (
              <li key={i}>
                <span className="muted">{fmtInstant(h.at)}</span> <code>{h.operation}</code> → <StatusBadge status={h.to} />
              </li>
            ))}
          </ol>
        )}
      </section>
    </div>
  );
}
