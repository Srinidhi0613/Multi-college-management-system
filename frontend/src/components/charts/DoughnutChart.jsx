import '../charts/chartSetup';
import { Doughnut } from 'react-chartjs-2';

const PALETTE = ['#4f46e5', '#06b6d4', '#16a34a', '#d97706', '#dc2626', '#7c3aed', '#0ea5e9', '#ec4899'];

export default function DoughnutChart({ labels, data, height = 260 }) {
  const chartData = {
    labels,
    datasets: [
      {
        data,
        backgroundColor: labels.map((_, i) => PALETTE[i % PALETTE.length]),
        borderWidth: 2,
        borderColor: 'var(--bg-surface)',
        hoverOffset: 6,
      },
    ],
  };

  const options = {
    responsive: true,
    maintainAspectRatio: false,
    cutout: '68%',
    plugins: {
      legend: {
        position: 'bottom',
        labels: { boxWidth: 10, boxHeight: 10, padding: 14, font: { size: 11 } },
      },
      tooltip: {
        backgroundColor: '#1c1d2e',
        padding: 10,
        cornerRadius: 8,
      },
    },
  };

  return (
    <div style={{ height }}>
      <Doughnut data={chartData} options={options} />
    </div>
  );
}
