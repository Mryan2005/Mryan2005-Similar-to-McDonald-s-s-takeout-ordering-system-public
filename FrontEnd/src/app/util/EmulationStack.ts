import {Stack} from './Stack';

/**
 * 这不是一个栈，这只是一个用数组模拟的栈，这将不会按照栈的定义来使用
 */
export class EmulationStack extends Stack {

    exists(item: any): boolean {
        return this.items.includes(item);
    }

    IsStackTop(item: any): boolean {
        return this.items[this.items.length - 1] === item;
    }
}
