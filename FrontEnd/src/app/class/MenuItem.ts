export interface NewDish {
    name: string;
    description: string;
    price: number;
    category: string;
    imageUrl: string;
    isAvailable: boolean;
}

export interface MenuItem extends NewDish {
    id: number;
}
