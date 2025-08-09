export interface Blog {
  title: string;
  description: string;
  url: string;
  urlToImage: string;
  publishedAt: string;
  sourceName: string;
}

export interface BlogPagination {
  data: Blog[];
  total: number;
  page: number;
  size: number;
  totalPages: number;
} 