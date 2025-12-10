import { injectable } from 'inversify';

@injectable()
export class RuleNameService {
    private currentRuleName: string;

    setCurrentRuleName(ruleName: string): void {
        this.currentRuleName = ruleName;
    }

    getCurrentRuleName(): string {
        if (!this.currentRuleName) {
            throw new Error('Current rule name is not set.');
        }
        return this.currentRuleName;
    }
}
