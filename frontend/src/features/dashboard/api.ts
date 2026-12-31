import { useQuery } from '@tanstack/react-query'
import { fetchMe } from '../auth/api'

export function useMeQuery() {
  return useQuery({ queryKey: ['me'], queryFn: fetchMe })
}
