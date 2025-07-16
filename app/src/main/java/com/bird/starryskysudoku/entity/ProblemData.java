package com.bird.starryskysudoku.entity;

public class ProblemData {
    public String row;
    public String col;
    public String value;
    public String block;
    public int status;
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
