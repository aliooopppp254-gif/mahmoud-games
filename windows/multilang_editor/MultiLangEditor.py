#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
MultiLangEditor — محرر نصوص متعدد اللغات محلي لنظام ويندوز
يدعم جميع لغات الكتابة (Unicode) بما في ذلك العربية والإنجليزية والصينية واليابانية وغيرها.
يعمل محلياً بدون إنترنت.
"""

import tkinter as tk
from tkinter import ttk, filedialog, messagebox, font as tkfont
import os
import sys

class MultiLangEditor:
    def __init__(self, root):
        self.root = root
        self.root.title("محرر نصوص متعدد اللغات — MultiLang Editor")
        self.root.geometry("1100x700")
        self.root.minsize(800, 500)

        self.current_file = None
        self.text_changed = False

        # إعداد الخطوط الافتراضية الداعمة لـ Unicode
        self.default_font = tkfont.Font(family="Segoe UI", size=12)
        self.available_families = sorted(tkfont.families())

        self._build_ui()
        self._bind_events()
        self._update_status("جاهز — يدعم جميع لغات الكتابة (Unicode)")

    def _build_ui(self):
        # شريط القوائم
        menubar = tk.Menu(self.root)
        self.root.config(menu=menubar)

        file_menu = tk.Menu(menubar, tearoff=0)
        file_menu.add_command(label="جديد (Ctrl+N)", command=self.new_file)
        file_menu.add_command(label="فتح (Ctrl+O)", command=self.open_file)
        file_menu.add_command(label="حفظ (Ctrl+S)", command=self.save_file)
        file_menu.add_command(label="حفظ باسم (Ctrl+Shift+S)", command=self.save_as_file)
        file_menu.add_separator()
        file_menu.add_command(label="خروج", command=self.root.quit)
        menubar.add_cascade(label="ملف", menu=file_menu)

        edit_menu = tk.Menu(menubar, tearoff=0)
        edit_menu.add_command(label="تراجع (Ctrl+Z)", command=self.text_area.edit_undo)
        edit_menu.add_command(label="إعادة (Ctrl+Y)", command=self.text_area.edit_redo)
        edit_menu.add_separator()
        edit_menu.add_command(label="قص (Ctrl+X)", command=lambda: self.text_area.event_generate("<<Cut>>"))
        edit_menu.add_command(label="نسخ (Ctrl+C)", command=lambda: self.text_area.event_generate("<<Copy>>"))
        edit_menu.add_command(label="لصق (Ctrl+V)", command=lambda: self.text_area.event_generate("<<Paste>>"))
        edit_menu.add_command(label="تحديد الكل (Ctrl+A)", command=self.select_all)
        menubar.add_cascade(label="تعديل", menu=edit_menu)

        view_menu = tk.Menu(menubar, tearoff=0)
        self.dir_var = tk.StringVar(value="rtl")
        view_menu.add_radiobutton(label="من اليمين لليسار (العربية)", variable=self.dir_var, value="rtl", command=self.set_direction_rtl)
        view_menu.add_radiobutton(label="من اليسار لليمين (الإنجليزية)", variable=self.dir_var, value="ltr", command=self.set_direction_ltr)
        view_menu.add_separator()
        view_menu.add_command(label="تكبير الخط (Ctrl++)", command=self.zoom_in)
        view_menu.add_command(label="تصغير الخط (Ctrl+-)", command=self.zoom_out)
        view_menu.add_command(label="الحجم الطبيعي (Ctrl+0)", command=self.zoom_reset)
        menubar.add_cascade(label="عرض", menu=view_menu)

        tools_menu = tk.Menu(menubar, tearoff=0)
        tools_menu.add_command(label="إحصائيات النص", command=self.show_stats)
        menubar.add_cascade(label="أدوات", menu=tools_menu)

        help_menu = tk.Menu(menubar, tearoff=0)
        help_menu.add_command(label="حول البرنامج", command=self.show_about)
        menubar.add_cascade(label="مساعدة", menu=help_menu)

        # شريط الأدوات
        toolbar = ttk.Frame(self.root)
        toolbar.pack(side=tk.TOP, fill=tk.X, padx=5, pady=5)

        ttk.Button(toolbar, text="جديد", command=self.new_file).pack(side=tk.RIGHT, padx=2)
        ttk.Button(toolbar, text="فتح", command=self.open_file).pack(side=tk.RIGHT, padx=2)
        ttk.Button(toolbar, text="حفظ", command=self.save_file).pack(side=tk.RIGHT, padx=2)

        ttk.Separator(toolbar, orient=tk.VERTICAL).pack(side=tk.RIGHT, padx=5, fill=tk.Y)

        ttk.Button(toolbar, text="اتجاه RTL", command=self.set_direction_rtl).pack(side=tk.RIGHT, padx=2)
        ttk.Button(toolbar, text="اتجاه LTR", command=self.set_direction_ltr).pack(side=tk.RIGHT, padx=2)

        ttk.Separator(toolbar, orient=tk.VERTICAL).pack(side=tk.RIGHT, padx=5, fill=tk.Y)

        self.bold_var = tk.BooleanVar()
        ttk.Checkbutton(toolbar, text="عريض", variable=self.bold_var, command=self.toggle_bold).pack(side=tk.RIGHT, padx=2)

        self.italic_var = tk.BooleanVar()
        ttk.Checkbutton(toolbar, text="مائل", variable=self.italic_var, command=self.toggle_italic).pack(side=tk.RIGHT, padx=2)

        # اختيار الخط والحجم
        ttk.Label(toolbar, text="الخط:").pack(side=tk.RIGHT, padx=(10, 2))
        self.font_combo = ttk.Combobox(toolbar, values=self.available_families, width=20, state="readonly")
        self.font_combo.set("Segoe UI")
        self.font_combo.pack(side=tk.RIGHT, padx=2)
        self.font_combo.bind("<<ComboboxSelected>>", self.change_font_family)

        ttk.Label(toolbar, text="الحجم:").pack(side=tk.RIGHT, padx=(10, 2))
        self.size_combo = ttk.Combobox(toolbar, values=[str(i) for i in range(8, 73)], width=5, state="readonly")
        self.size_combo.set("12")
        self.size_combo.pack(side=tk.RIGHT, padx=2)
        self.size_combo.bind("<<ComboboxSelected>>", self.change_font_size)

        # منطقة النص الرئيسية مع شريط تمرير
        container = ttk.Frame(self.root)
        container.pack(fill=tk.BOTH, expand=True, padx=5, pady=5)

        self.text_area = tk.Text(
            container,
            wrap=tk.WORD,
            undo=True,
            autoseparators=True,
            maxundo=-1,
            font=self.default_font,
            padx=10,
            pady=10,
            relief=tk.FLAT,
            borderwidth=0,
        )
        self.text_area.pack(side=tk.LEFT, fill=tk.BOTH, expand=True)

        scrollbar = ttk.Scrollbar(container, command=self.text_area.yview)
        scrollbar.pack(side=tk.RIGHT, fill=tk.Y)
        self.text_area.config(yscrollcommand=scrollbar.set)

        # تعيين اتجاه النص افتراضياً (RTL للعربية)
        self.text_area.config(direction="rtl")

        # شريط الحالة
        self.status_var = tk.StringVar()
        self.status_bar = ttk.Label(self.root, textvariable=self.status_var, relief=tk.SUNKEN, anchor=tk.E)
        self.status_bar.pack(side=tk.BOTTOM, fill=tk.X)

        # عداد الكلمات
        self.count_var = tk.StringVar(value="كلمات: 0 | أحرف: 0")
        self.count_label = ttk.Label(self.root, textvariable=self.count_var, relief=tk.SUNKEN, anchor=tk.W)
        self.count_label.pack(side=tk.BOTTOM, fill=tk.X)

    def _bind_events(self):
        self.text_area.bind("<<Modified>>", self.on_text_modified)
        self.text_area.bind("<KeyRelease>", self.on_text_modified)
        self.text_area.bind("<ButtonRelease-1>", self.on_text_modified)

    def on_text_modified(self, event=None):
        if self.text_area.edit_modified():
            self.text_changed = True
            self.root.title(f"*محرر نصوص متعدد اللغات — MultiLang Editor{' — ' + self.current_file if self.current_file else ''}")
            self.text_area.edit_modified(False)
        self.update_counts()

    def update_counts(self):
        content = self.text_area.get("1.0", tk.END + "-1c")
        words = len(content.split())
        chars = len(content)
        self.count_var.set(f"كلمات: {words} | أحرف: {chars}")

    def _update_status(self, msg):
        self.status_var.set(msg)

    # ---------- عمليات الملف ----------
    def new_file(self):
        if self.text_changed and not messagebox.askyesno("تأكيد", "هناك تعديلات غير محفوظة. هل تريد المتابعة؟"):
            return
        self.text_area.delete("1.0", tk.END)
        self.current_file = None
        self.text_changed = False
        self.root.title("محرر نصوص متعدد اللغات — MultiLang Editor")
        self._update_status("ملف جديد")

    def open_file(self):
        if self.text_changed and not messagebox.askyesno("تأكيد", "هناك تعديلات غير محفوظة. هل تريد المتابعة؟"):
            return
        path = filedialog.askopenfilename(
            defaultextension=".txt",
            filetypes=[("ملفات نصية", "*.txt"), ("جميع الملفات", "*.*")],
        )
        if not path:
            return
        try:
            with open(path, "r", encoding="utf-8") as f:
                content = f.read()
            self.text_area.delete("1.0", tk.END)
            self.text_area.insert("1.0", content)
            self.current_file = path
            self.text_changed = False
            self.root.title(f"محرر نصوص متعدد اللغات — MultiLang Editor — {os.path.basename(path)}")
            self._update_status(f"تم فتح: {path}")
        except Exception as e:
            messagebox.showerror("خطأ", f"تعذر فتح الملف:\n{e}")

    def save_file(self):
        if self.current_file:
            try:
                with open(self.current_file, "w", encoding="utf-8") as f:
                    f.write(self.text_area.get("1.0", tk.END + "-1c"))
                self.text_changed = False
                self.root.title(f"محرر نصوص متعدد اللغات — MultiLang Editor — {os.path.basename(self.current_file)}")
                self._update_status(f"تم الحفظ: {self.current_file}")
            except Exception as e:
                messagebox.showerror("خطأ", f"تعذر الحفظ:\n{e}")
        else:
            self.save_as_file()

    def save_as_file(self):
        path = filedialog.asksaveasfilename(
            defaultextension=".txt",
            filetypes=[("ملفات نصية", "*.txt"), ("جميع الملفات", "*.*")],
        )
        if not path:
            return
        try:
            with open(path, "w", encoding="utf-8") as f:
                f.write(self.text_area.get("1.0", tk.END + "-1c"))
            self.current_file = path
            self.text_changed = False
            self.root.title(f"محرر نصوص متعدد اللغات — MultiLang Editor — {os.path.basename(path)}")
            self._update_status(f"تم الحفظ باسم: {path}")
        except Exception as e:
            messagebox.showerror("خطأ", f"تعذر الحفظ:\n{e}")

    # ---------- التنسيق ----------
    def set_direction_rtl(self):
        self.text_area.config(direction="rtl")
        self._update_status("اتجاه النص: من اليمين لليسار (RTL)")

    def set_direction_ltr(self):
        self.text_area.config(direction="ltr")
        self._update_status("اتجاه النص: من اليسار لليمين (LTR)")

    def change_font_family(self, event=None):
        family = self.font_combo.get()
        size = int(self.size_combo.get())
        self.default_font.configure(family=family, size=size)
        self.text_area.configure(font=self.default_font)

    def change_font_size(self, event=None):
        family = self.font_combo.get()
        size = int(self.size_combo.get())
        self.default_font.configure(family=family, size=size)
        self.text_area.configure(font=self.default_font)

    def toggle_bold(self):
        weight = "bold" if self.bold_var.get() else "normal"
        self.default_font.configure(weight=weight)
        self.text_area.configure(font=self.default_font)

    def toggle_italic(self):
        slant = "italic" if self.italic_var.get() else "roman"
        self.default_font.configure(slant=slant)
        self.text_area.configure(font=self.default_font)

    def zoom_in(self):
        size = self.default_font.cget("size") + 1
        self.size_combo.set(str(size))
        self.change_font_size()

    def zoom_out(self):
        size = max(8, self.default_font.cget("size") - 1)
        self.size_combo.set(str(size))
        self.change_font_size()

    def zoom_reset(self):
        self.size_combo.set("12")
        self.change_font_size()

    def select_all(self):
        self.text_area.tag_add(tk.SEL, "1.0", tk.END)
        self.text_area.mark_set(tk.INSERT, "1.0")
        self.text_area.see(tk.INSERT)
        return "break"

    def show_stats(self):
        content = self.text_area.get("1.0", tk.END + "-1c")
        lines = content.count("\n") + 1
        words = len(content.split())
        chars = len(content)
        messagebox.showinfo("إحصائيات النص", f"الأسطر: {lines}\nالكلمات: {words}\nالأحرف: {chars}")

    def show_about(self):
        messagebox.showinfo(
            "حول البرنامج",
            "محرر نصوص متعدد اللغات — MultiLang Editor\nالإصدار 1.0\nيدعم جميع لغات الكتابة (Unicode)\nيعمل محلياً على نظام ويندوز بدون إنترنت.\n\nبإعداد محمود — باني آلات تتنفس كود",
        )


def main():
    root = tk.Tk()
    app = MultiLangEditor(root)
    root.mainloop()


if __name__ == "__main__":
    main()