import { useState } from 'react';
import * as projects from '../../api/projects.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import AssessmentForm from './AssessmentForm.jsx';
import DecisionForm from './DecisionForm.jsx';
import DocumentForm from './DocumentForm.jsx';
import FeedbackForm from './FeedbackForm.jsx';
import ScoreForm from './ScoreForm.jsx';
import TaskForm from './TaskForm.jsx';

const ACTION_ROLES = {
  submit: 'REQUESTER',
  recordFeedback: 'REQUESTER',
  startReview: 'EVALUATOR',
  recordAssessment: 'EVALUATOR',
  score: 'EVALUATOR',
  resubmitForReview: 'EVALUATOR',
  approve: 'HOD',
  reject: 'HOD',
  requestRework: 'HOD',
  pickForBacklog: 'IT_BA_LEAD',
  attachRequirementsDocument: 'IT_BA_LEAD',
  addTask: 'IT_BA_LEAD',
  updateTaskStatus: 'IT_BA_LEAD',
  startExecution: 'IT_BA_LEAD',
  completeProject: 'IT_BA_LEAD',
};

/** Workflow actions driven by the server's allowedActions list and filtered by role. */
export default function ActionPanel({ project, busy, run }) {
  const id = project.id;
  const { hasRole } = useAuth();
  const serverAllowed = project.allowedActions ?? [];
  const allowed = new Set(serverAllowed.filter((action) => !ACTION_ROLES[action] || hasRole(ACTION_ROLES[action])));
  const [pickedBy, setPickedBy] = useState('');

  const decide = (kind, body) => {
    const call = { approve: projects.approveProject, reject: projects.rejectProject, requestRework: projects.requestRework }[kind];
    return run(() => call(id, body));
  };

  const buttonActions = [
    { key: 'submit', label: 'Submit request', call: () => projects.submitProject(id) },
    { key: 'startReview', label: 'Start review', call: () => projects.startReview(id) },
    { key: 'resubmitForReview', label: 'Resubmit for review', call: () => projects.resubmitForReview(id) },
    { key: 'startExecution', label: 'Start execution', call: () => projects.startExecution(id) },
    { key: 'completeProject', label: 'Complete project', call: () => projects.completeProject(id) },
  ].filter((action) => allowed.has(action.key));

  const canDecide = allowed.has('approve') || allowed.has('reject') || allowed.has('requestRework');

  if (serverAllowed.length === 0) {
    return (
      <p className="muted">
        No further actions are available for this project (status: {project.status}).
      </p>
    );
  }

  if (allowed.size === 0) {
    return (
      <p className="muted">
        Your current role cannot perform the next action for this project (status: {project.status}).
      </p>
    );
  }

  return (
    <div className="actions">
      {buttonActions.length > 0 && (
        <div className="button-row">
          {buttonActions.map((action) => (
            <button key={action.key} disabled={busy} onClick={() => run(action.call)}>
              {action.label}
            </button>
          ))}
        </div>
      )}

      {allowed.has('pickForBacklog') && (
        <form className="card form inline" onSubmit={(e) => { e.preventDefault(); run(() => projects.pickForBacklog(id, { pickedBy })); }}>
          <h3>Pick for backlog</h3>
          <input aria-label="Picked by" placeholder="Picked by" value={pickedBy} onChange={(e) => setPickedBy(e.target.value)} />
          <button type="submit" disabled={busy}>Pick</button>
        </form>
      )}

      {allowed.has('recordAssessment') && (
        <AssessmentForm initial={project.assessment} busy={busy} onSubmit={(b) => run(() => projects.recordAssessment(id, b))} />
      )}
      {allowed.has('score') && (
        <ScoreForm busy={busy} onSubmit={(b) => run(() => projects.scoreProject(id, b))} />
      )}
      {canDecide && <DecisionForm allowed={allowed} busy={busy} onDecide={decide} />}
      {allowed.has('attachRequirementsDocument') && (
        <DocumentForm busy={busy} onSubmit={(b) => run(() => projects.attachRequirementsDocument(id, b))} />
      )}
      {allowed.has('addTask') && (
        <TaskForm busy={busy} onSubmit={(b) => run(() => projects.addTask(id, b))} />
      )}
      {allowed.has('recordFeedback') && (
        <FeedbackForm initial={project.feedback} busy={busy} onSubmit={(b) => run(() => projects.recordFeedback(id, b))} />
      )}
    </div>
  );
}
