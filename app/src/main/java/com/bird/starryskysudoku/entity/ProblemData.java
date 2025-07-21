package com.bird.starryskysudoku.entity;

public class ProblemData {
    /*方格所在行*/
    public String row;
    /*方格所在列*/
    public String col;
    /*方格的数值（1-9）*/
    public String value;
    /*方格所在大方块(从左到右，从上到下，1-9)*/
    public String block;
    /*有四个类型：SELECT_ON, BE_SELECTED, WRONG 和 SELECT_NONE,
    SELECT_ON 为选中一个方格后，其所在行、列和大方块内黄色高亮的方格的状态
    BE_SELECTED 为选中的那个方格的状态
    WRONG 为发生冲突的方格的状态
    SELECT_NONE 为除上述三种特殊状态之外的状态*/
    public int status;
    /*有两个类型：PROBLEM 和 EMPTY,
    PROBLEM 为题目数字方格,
    EMPTY 为要填写的空方格*/
    public int type;

    public boolean equalXY(int x,int y) {
        if(Integer.parseInt(row) == x && Integer.parseInt(col) == y) {
            return true;
        } else {
            return false;
        }
    }

    public boolean equalBlock(int block) {
        if(Integer.parseInt(this.block) == block) {
            return true;
        } else {
            return false;
        }
    }

    public boolean equalRow(int row) {
        if(Integer.parseInt(this.row) == row) {
            return true;
        } else {
            return false;
        }
    }

    public boolean equalCol(int col) {
        if(Integer.parseInt(this.col) == col) {
            return true;
        } else {
            return false;
        }
    }
}
