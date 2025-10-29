import React, { useState, useEffect } from 'react';
import axios from 'axios';

const ReportUpload = ({ adminUserId }) => {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState('');
  const [reports, setReports] = useState([]);

  // Fetch reports on mount and after upload
  const fetchReports = async () => {
    if (!adminUserId) return;
    try {
      const res = await axios.get(`http://localhost:8080/api/reports?userId=${adminUserId}`);
      setReports(res.data);
    } catch (err) {
      setReports([]);
      setError('Failed to fetch reports');
    }
  };

  useEffect(() => {
    fetchReports();
  }, [adminUserId]);

  // Handle file input change
  const handleFileChange = (e) => {
    setFile(e.target.files[0]);
    setError('');
  };

  // Upload the selected file
  const handleUpload = async () => {
    if (!file) {
      setError('Please select a file to upload');
      return;
    }
    if (!adminUserId) {
      setError('User not authenticated');
      return;
    }
    setUploading(true);
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('userId', adminUserId);
      await axios.post('http://localhost:8080/api/reports/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data',
        },
      });
      setFile(null);
      setError('');
      alert('File uploaded successfully');
      fetchReports();
    } catch (err) {
      setError('Upload failed: ' + (err.response?.data || err.message));
    } finally {
      setUploading(false);
    }
  };

  // Download report helper
  const downloadReport = (id, name) => {
    const url = `http://localhost:8080/api/reports/download/${id}`;
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', name);
    document.body.appendChild(link);
    link.click();
    link.remove();
  };

  return (
    <div className="container mt-4">
      <h3>Admin Report Upload</h3>
      <div className="mb-3">
        <input type="file" onChange={handleFileChange} />
        <button
          className="btn btn-primary ms-2"
          disabled={uploading}
          onClick={handleUpload}
        >
          {uploading ? 'Uploading...' : 'Upload'}
        </button>
        {error && <div className="text-danger mt-2">{error}</div>}
      </div>

      <h4>Uploaded Reports</h4>
      {reports.length === 0 ? (
        <p>No reports uploaded yet.</p>
      ) : (
        <table className="table table-striped">
          <thead>
            <tr>
              <th>Report Name</th>
              <th>Date Uploaded</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {reports.map((report) => (
              <tr key={report.id}>
                <td>{report.reportName || report.fileName || 'Unnamed'}</td>
                <td>{new Date(report.uploadedAt || report.createdAt).toLocaleString()}</td>
                <td>
                  <button
                    className="btn btn-outline-secondary btn-sm"
                    onClick={() => downloadReport(report.id, report.reportName || report.fileName)}
                  >
                    Download
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
};

export default ReportUpload;
