# كتاب تعليم البرمجة — من الصفر إلى الاحتراف

## المقدمة
البرمجة هي فن إعطاء تعليمات للحاسوب لحل مشكلات. هذا الكتاب يأخذك من المبتدئ المطلق إلى مبرمج قادر على بناء مشاريع حقيقية.

## الجزء الأول: الأسس

### الفصل 1: ما هي البرمجة؟
- البرمجة: كتابة تعليمات (كود) يفهمها الحاسوب.
- لغة البرمجة: مجموعة قواعد ورموز (Python, JavaScript, C++).
- المترجم (Compiler): يحول الكود إلى لغة الآلة.
- المفسر (Interpreter): يقرأ الكود سطرًا سطرًا (Python).

### الفصل 2: تثبيت البيئة
1. حمّل Python من python.org.
2. ثبت VS Code من code.visualstudio.com.
3. ثبت إضافة Python في VS Code.
4. افتح Terminal واكتب: python --version

### الفصل 3: أول برنامج
```python
print("مرحباً بالعالم")
```
شغّل: python hello.py

### الفصل 4: المتغيرات
```python
name = "محمود"        # نص (str)
age = 25              # عدد صحيح (int)
price = 99.5          # عدد عشري (float)
is_active = True      # منطقي (bool)
nothing = None        # لا شيء (NoneType)
```

### الفصل 5: العمليات
```python
a, b = 10, 3
print(a + b)   # 13
print(a - b)   # 7
print(a * b)   # 30
print(a / b)   # 3.333
print(a // b)  # 3 (قسمة صحيحة)
print(a % b)   # 1 (باقي القسمة)
print(a ** b)  # 1000 (أس)
```

### الفصل 6: الإدخال والإخراج
```python
name = input("اكتب اسمك: ")
print(f"مرحباً {name}!")
age = int(input("اكتب عمرك: "))
print(f"عمرك بعد 5 سنوات: {age + 5}")
```

### الفصل 7: الشروط
```python
score = int(input("درجتك: "))
if score >= 90:
    print("ممتاز")
elif score >= 70:
    print("جيد جداً")
elif score >= 50:
    print("جيد")
else:
    print("راسب")
```

### الفصل 8: الحلقات
```python
# for
for i in range(1, 6):
    print(i)

# while
n = 1
while n <= 5:
    print(n)
    n += 1

# break / continue
for i in range(10):
    if i == 5:
        break
    if i == 2:
        continue
    print(i)
```

### الفصل 9: القوائم (Lists)
```python
fruits = ["تفاح", "موز", "عنب"]
fruits.append("مانجو")
fruits.insert(1, "برتقال")
fruits.remove("موز")
print(fruits[0])       # تفاح
print(len(fruits))     # 3
print(fruits[-1])      # آخر عنصر
print(fruits[1:3])     # شريحة
```

### الفصل 10: القواميس (Dictionaries)
```python
user = {"name": "محمود", "age": 25, "city": "القاهرة"}
print(user["name"])
user["email"] = "m@example.com"
for key, value in user.items():
    print(f"{key}: {value}")
```

### الفصل 11: المجموعات (Sets) والصفوف (Tuples)
```python
# Tuple — غير قابل للتعديل
coords = (10, 20)
print(coords[0])

# Set — بدون تكرار
unique = {1, 2, 2, 3}
print(unique)  # {1, 2, 3}
```

### الفصل 12: الدوال (Functions)
```python
def greet(name, greeting="مرحباً"):
    return f"{greeting} {name}"

def add(*args):
    return sum(args)

def info(**kwargs):
    for k, v in kwargs.items():
        print(f"{k}: {v}")

print(greet("أحمد"))
print(add(1, 2, 3, 4))
info(name="محمود", age=25)
```

### الفصل 13: Lambda والدوال المدمجة
```python
square = lambda x: x * x
print(square(5))  # 25

numbers = [1, 2, 3, 4, 5]
print(list(map(square, numbers)))        # [1, 4, 9, 16, 25]
print(list(filter(lambda x: x > 2, numbers)))  # [3, 4, 5]
```

### الفصل 14: التعامل مع الملفات
```python
# كتابة
with open("data.txt", "w", encoding="utf-8") as f:
    f.write("سطر أول\nسطر ثاني\n")

# قراءة
with open("data.txt", "r", encoding="utf-8") as f:
    content = f.read()
    print(content)

# إضافة
with open("data.txt", "a", encoding="utf-8") as f:
    f.write("سطر ثالث\n")

# قراءة سطرًا سطرًا
with open("data.txt", "r", encoding="utf-8") as f:
    for line in f:
        print(line.strip())
```

### الفصل 15: معالجة الأخطاء
```python
try:
    num = int(input("رقم: "))
    result = 100 / num
except ValueError:
    print("أدخل رقمًا صحيحًا")
except ZeroDivisionError:
    print("لا يمكن القسمة على صفر")
except Exception as e:
    print(f"خطأ: {e}")
else:
    print(f"النتيجة: {result}")
finally:
    print("انتهى")
```

## الجزء الثاني: البرمجة الكائنية (OOP)

### الفصل 16: الأصناف والكائنات
```python
class Car:
    def __init__(self, brand, year):
        self.brand = brand
        self.year = year
        self.speed = 0

    def accelerate(self, amount):
        self.speed += amount
        return self.speed

    def __str__(self):
        return f"{self.brand} ({self.year}) — {self.speed} km/h"

my_car = Car("تويوتا", 2020)
my_car.accelerate(50)
print(my_car)
```

### الفصل 17: الوراثة (Inheritance)
```python
class Animal:
    def __init__(self, name):
        self.name = name
    def speak(self):
        return "..."

class Dog(Animal):
    def speak(self):
        return f"{self.name}: woof!"

class Cat(Animal):
    def speak(self):
        return f"{self.name}: meow!"

for animal in [Dog("ريكس"), Cat("مياو")]:
    print(animal.speak())
```

### الفصل 18: التغليف (Encapsulation)
```python
class BankAccount:
    def __init__(self, balance=0):
        self.__balance = balance  # خاص

    def deposit(self, amount):
        if amount > 0:
            self.__balance += amount

    def withdraw(self, amount):
        if 0 < amount <= self.__balance:
            self.__balance -= amount
            return True
        return False

    def get_balance(self):
        return self.__balance
```

### الفصل 19: التعددية (Polymorphism)
```python
class Shape:
    def area(self):
        raise NotImplementedError

class Circle(Shape):
    def __init__(self, r):
        self.r = r
    def area(self):
        return 3.14159 * self.r ** 2

class Rectangle(Shape):
    def __init__(self, w, h):
        self.w, self.h = w, h
    def area(self):
        return self.w * self.h

for shape in [Circle(5), Rectangle(4, 6)]:
    print(shape.area())
```

## الجزء الثالث: مفاهيم متقدمة

### الفصل 20: Comprehensions
```python
squares = [x**2 for x in range(10)]
evens = [x for x in range(20) if x % 2 == 0]
matrix = [[i*j for j in range(5)] for i in range(5)]
word_lengths = {w: len(w) for w in ["python", "java", "rust"]}
```

### الفصل 21: Generators
```python
def fibonacci(n):
    a, b = 0, 1
    for _ in range(n):
        yield a
        a, b = b, a + b

for num in fibonacci(10):
    print(num, end=" ")
```

### الفصل 22: Decorators
```python
def timer(func):
    import time
    def wrapper(*args, **kwargs):
        start = time.time()
        result = func(*args, **kwargs)
        print(f"{func.__name__} took {time.time()-start:.4f}s")
        return result
    return wrapper

@timer
def slow_function():
    import time
    time.sleep(1)
    return "done"

slow_function()
```

### الفصل 23: Context Managers
```python
class FileManager:
    def __init__(self, filename, mode):
        self.filename = filename
        self.mode = mode
    def __enter__(self):
        self.file = open(self.filename, self.mode, encoding="utf-8")
        return self.file
    def __exit__(self, *args):
        self.file.close()

with FileManager("test.txt", "w") as f:
    f.write("hello")
```

### الفصل 24: Multithreading
```python
import threading
import time

def worker(name):
    print(f"{name} started")
    time.sleep(2)
    print(f"{name} finished")

threads = []
for i in range(5):
    t = threading.Thread(target=worker, args=(f"Thread-{i}",))
    threads.append(t)
    t.start()

for t in threads:
    t.join()
print("All done")
```

### الفصل 25: Regular Expressions
```python
import re

text = "Email: test@example.com, Phone: +964-770-123-4567"
emails = re.findall(r'\S+@\S+\.\S+', text)
phones = re.findall(r'\+?\d[\d\-]{8,}', text)
print(emails, phones)

clean = re.sub(r'\s+', ' ', text)
print(clean)
```

## الجزء الرابع: مشاريع عملية

### الفصل 26: مشروع — آلة حاسبة
```python
def calculator():
    while True:
        expr = input("أدخل عملية (أو 'exit'): ")
        if expr.lower() == "exit":
            break
        try:
            print(f"= {eval(expr)}")
        except Exception as e:
            print(f"خطأ: {e}")

calculator()
```

### الفصل 27: مشروع — مدير مهام (CLI)
```python
import json, os

FILE = "tasks.json"

def load():
    if os.path.exists(FILE):
        with open(FILE, "r", encoding="utf-8") as f:
            return json.load(f)
    return []

def save(tasks):
    with open(FILE, "w", encoding="utf-8") as f:
        json.dump(tasks, f, ensure_ascii=False, indent=2)

def main():
    tasks = load()
    while True:
        print("\n1. إضافة  2. عرض  3. حذف  4. خروج")
        choice = input("اختيار: ")
        if choice == "1":
            t = input("المهمة: ")
            tasks.append({"task": t, "done": False})
            save(tasks)
        elif choice == "2":
            for i, t in enumerate(tasks, 1):
                status = "✓" if t["done"] else "✗"
                print(f"{i}. [{status}] {t['task']}")
        elif choice == "3":
            idx = int(input("رقم: ")) - 1
            if 0 <= idx < len(tasks):
                tasks.pop(idx)
                save(tasks)
        elif choice == "4":
            break

main()
```

### الفصل 28: مشروع — Web Scraper
```python
import requests
from bs4 import BeautifulSoup

def scrape(url):
    r = requests.get(url, timeout=10)
    soup = BeautifulSoup(r.text, "html.parser")
    title = soup.title.string if soup.title else "No title"
    links = [a["href"] for a in soup.find_all("a", href=True)]
    images = [img["src"] for img in soup.find_all("img", src=True)]
    return {"title": title, "links": links[:20], "images": images[:20]}

result = scrape("https://example.com")
print(result["title"])
for link in result["links"]:
    print(link)
```

### الفصل 29: مشروع — REST API (Flask)
```python
from flask import Flask, jsonify, request

app = Flask(__name__)
items = []

@app.route("/items", methods=["GET"])
def get_items():
    return jsonify(items)

@app.route("/items", methods=["POST"])
def add_item():
    data = request.get_json()
    items.append(data)
    return jsonify({"status": "created"}), 201

@app.route("/items/<int:idx>", methods=["DELETE"])
def delete_item(idx):
    if 0 <= idx < len(items):
        items.pop(idx)
        return jsonify({"status": "deleted"})
    return jsonify({"error": "not found"}), 404

if __name__ == "__main__":
    app.run(debug=True)
```

### الفصل 30: مشروع — Chatbot بسيط
```python
import random

responses = {
    "hello": ["مرحباً!", "أهلاً!", "هلا!"],
    "how are you": ["بخير، شكراً!", "ممتاز!"],
    "bye": ["إلى اللقاء!", "مع السلامة!"],
}

def chatbot():
    print("Chatbot: مرحباً! (اكتب 'exit' للخروج)")
    while True:
        user = input("You: ").lower().strip()
        if user == "exit":
            print("Chatbot: مع السلامة!")
            break
        found = False
        for key in responses:
            if key in user:
                print(f"Chatbot: {random.choice(responses[key])}")
                found = True
                break
        if not found:
            print("Chatbot: لم أفهم، حاول مرة أخرى.")

chatbot()
```

## الجزء الخامس: أدوات ومكتبات

### الفصل 31: pip وإدارة الحزم
```bash
pip install requests flask beautifulsoup4 numpy pandas
pip list
pip freeze > requirements.txt
pip install -r requirements.txt
```

### الفصل 32: Git وGitHub
```bash
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/user/repo.git
git push -u origin main
```

### الفصل 33: Virtual Environments
```bash
python -m venv venv
# Windows
venv\Scripts\activate
# Linux/Mac
source venv/bin/activate
pip install -r requirements.txt
```

### الفصل 34: Testing (pytest)
```python
# test_math.py
def add(a, b):
    return a + b

def test_add():
    assert add(2, 3) == 5
    assert add(-1, 1) == 0
    assert add(0, 0) == 0
```
```bash
pip install pytest
pytest -v
```

### الفصل 35: Type Hints
```python
from typing import List, Dict, Optional

def process(items: List[int]) -> Dict[str, int]:
    return {"sum": sum(items), "count": len(items)}

def find_user(user_id: int) -> Optional[Dict]:
    return None
```

## الجزء السادس: خارطة الطريق

### بعد هذا الكتاب:
1. تطوير الويب: HTML, CSS, JavaScript, React, Node.js
2. علوم البيانات: NumPy, Pandas, Matplotlib, Scikit-learn
3. الذكاء الاصطناعي: TensorFlow, PyTorch, LLMs
4. الأمن السيبراني: Web Exploitation, Reverse Engineering
5. تطوير الألعاب: Pygame, Unity (C#)
6. الأنظمة: Linux, Docker, Kubernetes

### نصائح أخيرة:
- تدرب يومياً (30 دقيقة على الأقل).
- اقرأ كود الآخرين (GitHub).
- ابنِ مشاريع حقيقية.
- لا تخف من الأخطاء — هي معلمك الأفضل.
- انضم لمجتمعات (Discord, Reddit, Stack Overflow).

## الخاتمة
البرمجة رحلة، وليس وجهة. كل سطر كود تكتبه يقربك من هدفك. استمر، وستصل.

نهاية الكتاب.
```