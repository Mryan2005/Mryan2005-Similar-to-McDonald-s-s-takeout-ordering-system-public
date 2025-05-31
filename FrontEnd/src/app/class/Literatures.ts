/**
 * 文献类的定义
 */
export interface Literature {
    /**
     * 当前页面里面的文献ID
     */
    id: number;

    /**
     * 文献的主要责任者
     */
    PrimaryResponsiblePerson: string;

    /**
     * 文献名称
     */
    paperTitle: string;

    /**
     * 文献类型
     */
    type: string

    /**
     * 文献的出版地
     */
    publishLocation: string;

    /**
     * 文献的出版者
     */
    publisher: string;

    /**
     * 文献的出版年份
     */
    yearOfPublication: string;

    /**
     * 文献的链接
     */
    url: string;
}
