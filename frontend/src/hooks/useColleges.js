import { useEffect, useState } from 'react';
import collegeService from '../services/collegeService';

export default function useColleges() {
  const [colleges, setColleges] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let mounted = true;
    collegeService
      .getAll({ size: 200, sortBy: 'name', sortDir: 'asc' })
      .then((res) => {
        if (mounted) setColleges(res.data?.content || []);
      })
      .finally(() => mounted && setLoading(false));
    return () => {
      mounted = false;
    };
  }, []);

  return { colleges, loading };
}
