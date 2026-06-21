import '../charts/chartSetup';
import { Bar } from 'react-chartjs-2';

const PALETTE = ['#4f46e5', '#06b6d4', '#16a34a', '#d97706', '#dc2626', '#7c3aed', '#0ea5e9'];

export default function BarChart({ labels, data, label = 'Value', height = 260, horizontal = false }) {
  const chartData = {
    labels,
    datasets: [
      {
        label,
        data,
        backgroundColor: labels.map((_, i) => PALETTE[i % PALETTE.length]),
        borderRadius: 8,
        maxBarThickness: 42,
      },
    ],
  };

  const options = {
    indexAxis: horizontal ? 'y' : 'x',
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false },
      tooltip: {
        backgroundColor: '#1c1d2e',
        padding: 10,
        cornerRadius: 8,
      },
    },
    scales: {
      x: { grid: { display: !horizontal, color: 'rgba(128,128,128,0.1)' }, ticks: { font: { size: 11 } } },
      y: { grid: { display: horizontal, color: 'rgba(128,128,128,0.1)' }, ticks: { font: { size: 11 } }, beginAtZero: true },
    },
  };

  return (
    <div style={{ height }}>
      <Bar data={chartData} options={options} />
    </div>
  );
}
