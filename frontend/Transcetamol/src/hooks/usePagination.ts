import type { TreatmentResponse } from "../types/medical";
import { secureFetch } from "../services/api";

export interface Page<T> {
  content: T[];
  number: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export function getTreatmentsPage(
  page: number,
  size = 10,
): Promise<Page<TreatmentResponse>> {
  const params = new URLSearchParams({
    page: page.toString(),
    size: size.toString(),
  });
  return secureFetch(`/medical/folders/me/treatments?${params}`) as Promise<
    Page<TreatmentResponse>
  >;
}

// export function useInfiniteQueryPagination(userId: string) {
//     return useInfiniteQuery({
//         queryKey:
//     })
// }
