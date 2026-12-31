package com.boryaaddon.client;

final class WardrobeLayout {
   static final int ITEM = 0;
   static final int COLOR = 10;
   static final int STYLE = 26;
   static final int SLOT = 32;
   static final int SPIN = 35;
   static final int WIND = 36;
   static final int RESET = 37;
   static final int SHUFFLE = 38;
   static final int CLEAR = 39;
   static final int UNDO = 40;
   static final int REDO = 41;
   static final int APPLY = 42;
   static final int COUNT = 43;
   final WardrobeLayout.Box panel;
   final WardrobeLayout.Box stage;
   final WardrobeLayout.Box[] boxes = new WardrobeLayout.Box[43];
   final int paletteY;
   final int rightX;
   final int rightW;
   final int shelfY;

   WardrobeLayout(int width, int height) {
      int w = Math.min(466, width - 8);
      int h = Math.min(276, height - 8);
      int x = (width - w) / 2;
      int y = (height - h) / 2;
      this.panel = new WardrobeLayout.Box(x, y, w, h);
      int bodyY = y + 24;
      int pad = 7;
      int gap = 6;
      int inner = w - 2 * pad;
      int leftW = (inner - gap) * 35 / 100;
      int left = x + pad;
      int foot = y + h - 25;
      int bodyH = foot - 6 - bodyY;
      this.rightX = left + leftW + gap;
      this.rightW = inner - leftW - gap;
      int styleH = h >= 255 ? 18 : 15;
      int swatchH = h >= 255 ? 14 : 11;
      int styleY = foot - 6 - (styleH * 2 + 2);
      int swatchY = styleY - 5 - (swatchH * 2 + 3);
      this.paletteY = swatchY - 12;
      int cardEnd = this.paletteY - 4;
      int size = cardEnd - bodyY;

      for (int i = 0; i < 10; i++) {
         int row = i / 2;
         int a = (size + 2) * row / 5;
         int b = (size + 2) * (row + 1) / 5;
         this.boxes[0 + i] = column(this.rightX, bodyY + a, this.rightW, b - a - 2, 2, i % 2, 3);
      }

      for (int i = 0; i < 16; i++) {
         this.boxes[10 + i] = column(this.rightX, swatchY + i / 8 * (swatchH + 3), this.rightW, swatchH, 8, i % 8, 3);
      }

      for (int i = 0; i < 6; i++) {
         this.boxes[26 + i] = column(this.rightX, styleY + i / 3 * (styleH + 2), this.rightW, styleH, 3, i % 3, 3);
      }

      int shelfH = h >= 255 ? 19 : 16;
      int slotY = foot - 6 - shelfH;
      this.shelfY = slotY - 12;
      this.stage = new WardrobeLayout.Box(left, bodyY, leftW, bodyH - shelfH - 16);

      for (int i = 0; i < 3; i++) {
         this.boxes[32 + i] = column(left, slotY, leftW, shelfH, 3, i, 3);
         this.boxes[35 + i] = column(left + 4, bodyY + 4, leftW - 8, 15, 3, i, 2);
      }

      int[] offsets = new int[]{0, 230, 430, 602, 774, 1000};

      for (int i = 0; i < 5; i++) {
         int a = (inner + 3) * offsets[i] / 1000;
         int b = (inner + 3) * offsets[i + 1] / 1000;
         this.boxes[38 + i] = new WardrobeLayout.Box(left + a, foot, b - a - 3, 18);
      }
   }

   private static WardrobeLayout.Box column(int x, int y, int w, int h, int count, int col, int gap) {
      int a = (w + gap) * col / count;
      int b = (w + gap) * (col + 1) / count;
      return new WardrobeLayout.Box(x + a, y, b - a - gap, h);
   }

   int hit(double x, double y) {
      for (int i = 0; i < 43; i++) {
         if (this.boxes[i].has(x, y)) {
            return i;
         }
      }

      return -1;
   }

   record Box(int x, int y, int w, int h) {
      int right() {
         return this.x + this.w;
      }

      int bottom() {
         return this.y + this.h;
      }

      int cx() {
         return this.x + this.w / 2;
      }

      int cy() {
         return this.y + this.h / 2;
      }

      boolean has(double px, double py) {
         return px >= this.x && px < this.right() && py >= this.y && py < this.bottom();
      }
   }
}
