package com.bird.starryskysudoku.entity;

public class TagData {
    public String[] tags;

    public TagData() {
        this.tags = new String[]
                {"0", "0", "0",
                 "0", "0", "0",
                 "0", "0", "0"};
    }

    public void setTag(String num) {
        int i = Integer.parseInt(num);
        tags[i-1] = num;
    }

    public boolean haveTag(String num) {
        int i = Integer.parseInt(num);
        if(!tags[i-1].equals("0")) {
            return true;
        } else {
            return false;
        }
    }
    public void deleteTag(String num) {
        int i = Integer.parseInt(num);
        tags[i-1] = "0";
    }
}
