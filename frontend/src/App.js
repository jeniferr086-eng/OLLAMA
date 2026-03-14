import React, { useState } from 'react';

function App() {
  const [prompt, setPrompt] = useState('');
  const [result, setResult] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setResult('');
    try {
      const response = await fetch('http://localhost:8081/api/ollama/generate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ prompt })
      });
      if (!response.ok) throw new Error('API error');
      const data = await response.json();
      setResult(data.result || JSON.stringify(data));
    } catch (err) {
      setError('Failed to fetch: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ maxWidth: 500, margin: '2rem auto', fontFamily: 'Arial' }}>
      <h2>Ollama Prompt Generator</h2>
      <form onSubmit={handleSubmit}>
        <input
          type="text"
          value={prompt}
          onChange={e => setPrompt(e.target.value)}
          placeholder="Enter prompt"
          style={{ width: '100%', padding: 8 }}
          required
        />
        <button type="submit" style={{ marginTop: 10, padding: 8 }} disabled={loading}>
          {loading ? 'Generating...' : 'Generate'}
        </button>
      </form>
      {result && (
        <div style={{ marginTop: 20, color: 'green' }}><b>Result:</b> {result}</div>
      )}
      {error && (
        <div style={{ marginTop: 20, color: 'red' }}><b>Error:</b> {error}</div>
      )}
    </div>
  );
}

export default App;

