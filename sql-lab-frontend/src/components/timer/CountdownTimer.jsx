import React, { useState, useEffect } from 'react';

export const CountdownTimer = ({ endTime, onTimeUp }) => {
  const [timeLeft, setTimeLeft] = useState('');
  const [isWarning, setIsWarning] = useState(false);

  useEffect(() => {
    const calculateTime = () => {
      const end = new Date(endTime).getTime();
      const now = new Date().getTime();
      const diff = end - now;

      if (diff <= 0) {
        setTimeLeft('00:00:00');
        if (onTimeUp) onTimeUp();
        return;
      }

      if (diff < 5 * 60 * 1000) {
        setIsWarning(true);
      }

      const hours = Math.floor(diff / (1000 * 60 * 60));
      const minutes = Math.floor((diff % (1000 * 60 * 60)) / (1000 * 60));
      const seconds = Math.floor((diff % (1000 * 60)) / 1000);

      const format = (n) => (n < 10 ? `0${n}` : n);
      setTimeLeft(`${format(hours)}:${format(minutes)}:${format(seconds)}`);
    };

    calculateTime();
    const interval = setInterval(calculateTime, 1000);
    return () => clearInterval(interval);
  }, [endTime]);

  return (
    <div style={{
      display: 'inline-flex',
      alignItems: 'center',
      gap: '8px',
      padding: '8px 16px',
      borderRadius: '8px',
      background: isWarning ? 'rgba(244, 63, 94, 0.2)' : 'rgba(99, 102, 241, 0.2)',
      border: `1px solid ${isWarning ? 'var(--accent-rose)' : 'var(--accent-primary)'}`,
      color: isWarning ? 'var(--accent-rose)' : 'var(--accent-cyan)',
      fontFamily: 'var(--font-mono)',
      fontWeight: 700,
      fontSize: '1.1rem'
    }}>
      <span>⏱ Time Remaining:</span>
      <span>{timeLeft}</span>
    </div>
  );
};
