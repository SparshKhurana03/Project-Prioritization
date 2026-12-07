import { useState } from 'react';
import * as projects from '../../api/projects.js';
import AssessmentForm from './AssessmentForm.jsx';
import DecisionForm from './DecisionForm.jsx';
import DocumentForm from './DocumentForm.jsx';
import FeedbackForm from './FeedbackForm.jsx';
import ScoreForm from './ScoreForm.jsx';
import TaskForm from './TaskForm.jsx';

/** Every workflow action for a project. */
export default function ActionPanel({ project, busy, run }) {
  const id = project.id;
  const [pickedBy, setPickedBy] = useState('');

  const decide = (kind, body) => {
    const call = { approve: projects.approveProject, reject: projects.rejectProject, requestRework: projects.requestRework }[kind];
    return run(() => call(id, body));
  };

  return (
    <div className="actions">
      <div className="button-row">
        <button disabled={busy} onClick={() => run(() => projects.submitProject(id))}>Submit request</button>
        <button disabled={busy} onClick={() => run(() => projects.startReview(id))}>Start review</button>
        <button disabled={busy} onClick={() => run(() => projects.resubmitForReview(id))}>Resubmit for review</button>
        <button disabled={busy} onClick={() => run(() => projects.startExecution(id))}>Start execution</button>
        <button disabled={busy} onClick={() => run(() => projects.completeProject(id))}>Complete project</button>
      </div>

      <form className="card form inline" onSubmit={(e) => { e.preventDefault(); run(() => projects.pickForBacklog(id, { pickedBy })); }}>
        <h3>Pick for backlog</h3>
        <input aria-label="Picked by" placeholder="Picked by" value={pickedBy} onChange={(e) => setPickedBy(e.target.value)} />
        <button type="submit" disabled={busy}>Pick</button>
      </form>

      <AssessmentForm initial={project.assessment} busy={busy} onSubmit={(b) => run(() => projects.recordAssessment(id, b))} />
      <ScoreForm busy={busy} onSubmit={(b) => run(() => projects.scoreProject(id, b))} />
      <DecisionForm allowed={new Set(['approve', 'reject', 'requestRework'])} busy={busy} onDecide={decide} />
      <DocumentForm busy={busy} onSubmit={(b) => run(() => projects.attachRequirementsDocument(id, b))} />
      <TaskForm busy={busy} onSubmit={(b) => run(() => projects.addTask(id, b))} />
      <FeedbackForm busy={busy} onSubmit={(b) => run(() => projects.recordFeedback(id, b))} />
    </div>
  );
}
