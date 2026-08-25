import { useEffect } from 'react';


export default function ConfirmationPopup({ message,confirmationId,onConfirm,onCancel}) {
  return (
  <div className="modal-backdrop">
      <div className="modal" onClick={(event) => event.stopPropagation()}>
        <h2>Confirm</h2>
        <div>{message}</div>
        <button onClick={() => onConfirm(confirmationId)}>yes</button>
        <button onClick={() => onCancel(null)}>no</button>
      </div>
    </div>
  );
}
