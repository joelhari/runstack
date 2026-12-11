import { Activity } from './activity';

export interface ActivityPage {
  content: Activity[];
  page: {
    number: number;
    size: number;
    totalElements: number;
    totalPages: number;
  };
}
