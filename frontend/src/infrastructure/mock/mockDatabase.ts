export type { PublicChampionshipSummary } from "./mockTypes";
export { delay } from "./mockStorage";

import { authMockRepository } from "./repositories/authMockRepository";
import { championshipMockRepository } from "./repositories/championshipMockRepository";
import { competitionMockRepository } from "./repositories/competitionMockRepository";
import { refereeMockRepository } from "./repositories/refereeMockRepository";
import { registrationMockRepository } from "./repositories/registrationMockRepository";
import { teamMockRepository } from "./repositories/teamMockRepository";

export const mockDatabase = {
  ...authMockRepository,
  ...teamMockRepository,
  ...championshipMockRepository,
  ...registrationMockRepository,
  ...competitionMockRepository,
  ...refereeMockRepository,
};