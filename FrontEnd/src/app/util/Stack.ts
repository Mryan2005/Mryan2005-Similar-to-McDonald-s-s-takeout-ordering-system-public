export class Stack {
    protected items: any[] = [];

    push(item: any): void {
        this.items.push(item);
    }

    pop(): any {
        return this.items.pop();
    }

    top(): any {
        return this.items[this.items.length - 1];
    }

    empty(): boolean {
        return this.items.length === 0;
    }

    size(): number {
        return this.items.length;
    }

    clear(): void {
        this.items = [];
    }
}
