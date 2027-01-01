"""One Java file as text, with the few things a careful search and replace needs: strings and comments masked out, matching
brackets, arguments of a call, the expression in front of a dot, declared types. No compiler, no packages."""
import re


def mask(text):
    """The same text, same length, with comments and the inside of strings blanked."""
    out, i, n = list(text), 0, len(text)
    while i < n:
        c = text[i]
        if c == "/" and text[i:i + 2] == "//":
            j = text.find("\n", i)
            j = n if j < 0 else j
        elif c == "/" and text[i:i + 2] == "/*":
            j = text.find("*/", i + 2)
            j = n if j < 0 else j + 2
        elif text[i:i + 3] == '"""':
            j = text.find('"""', i + 3)
            j = n if j < 0 else j + 3
            for k in range(i + 1, j - 1):
                if out[k] != "\n":
                    out[k] = " "
            i = j
            continue
        elif c in "\"'":
            j = i + 1
            while j < n and text[j] != c and text[j] != "\n":
                j += 2 if text[j] == "\\" else 1
            for k in range(i + 1, min(j, n)):
                out[k] = " "
            i = j + 1
            continue
        else:
            i += 1
            continue
        for k in range(i, j):
            if out[k] != "\n":
                out[k] = " "
        i = j
    return "".join(out)


PAIRS = {"(": ")", "[": "]", "{": "}"}
BACK = {v: k for k, v in PAIRS.items()}
CONTROL = {"if", "for", "while", "switch", "catch", "synchronized", "return", "new", "else", "try", "do", "throw", "assert", "super", "this"}


class Method:
    def __init__(self, **kw):
        self.__dict__.update(kw)


class Call:
    """name, start (of the name or of 'new'), open, close, args as texts, spans of the args."""

    def __init__(self, source, match, open_at):
        self.source, self.match = source, match
        self.start, self.open = match.start(), open_at
        self.close = source.closing(open_at)
        self.spans = source.split(self.open + 1, self.close) if self.close is not None else []
        self.args = [source.text[a:b].strip() for a, b in self.spans]
        self.end = (self.close or open_at) + 1


class Source:
    def __init__(self, text, path=""):
        self.path = path
        self._text = text
        self._mask = None

    @property
    def text(self):
        return self._text

    @text.setter
    def text(self, value):
        self._text, self._mask = value, None

    @property
    def code(self):
        if self._mask is None:
            self._mask = mask(self._text)
        return self._mask

    # --- brackets and arguments
    def closing(self, at):
        code, stack = self.code, []
        for i in range(at, len(code)):
            c = code[i]
            if c in PAIRS:
                stack.append(PAIRS[c])
            elif c in BACK:
                if not stack or stack.pop() != c:
                    return None
                if not stack:
                    return i
        return None

    def opening(self, at):
        code, stack = self.code, []
        for i in range(at, -1, -1):
            c = code[i]
            if c in BACK:
                stack.append(BACK[c])
            elif c in PAIRS:
                if not stack or stack.pop() != c:
                    return None
                if not stack:
                    return i
        return None

    def split(self, start, end):
        """Spans between the commas of the top level."""
        code, depth, spans, at, angle = self.code, 0, [], start, 0
        for i in range(start, end):
            c = code[i]
            if c in PAIRS:
                depth += 1
            elif c in BACK:
                depth -= 1
            elif c == "<" and re.match(r"<[\w\s,.?<>\[\]&]*>\s*[({:\w]", code[i:end]) and re.search(r"[A-Z]\w*$", code[start:i]):
                angle += 1
            elif c == ">" and angle and code[i - 1] != "-":
                angle -= 1
            elif c == "," and depth == 0 and angle == 0:
                spans.append((at, i))
                at = i + 1
        if code[at:end].strip() or spans:
            spans.append((at, end))
        return spans

    def receiver(self, dot):
        """Start of the expression whose member is taken at this dot."""
        code, i = self.code, dot - 1
        while True:
            while i >= 0 and code[i].isspace():
                i -= 1
            if i < 0:
                return 0
            if code[i] in ")]":
                i = self.opening(i)
                if i is None:
                    return dot
                i -= 1
                while i >= 0 and code[i].isspace():
                    i -= 1
                if i < 0 or not (code[i].isalnum() or code[i] in "_$>"):
                    if i >= 0 and code[i] in ")]":
                        continue
                    return self.skip_space(i + 1)
                if code[i] == ">":                                       # new Thing<>(...)
                    depth = 0
                    while i >= 0:
                        depth += {">": 1, "<": -1}.get(code[i], 0)
                        i -= 1
                        if depth == 0:
                            break
            elif code[i] == '"':
                i = code.rfind('"', 0, i)
                return i
            j = i
            while j >= 0 and (code[j].isalnum() or code[j] in "_$"):
                j -= 1
            if j == i:
                return self.skip_space(i + 1)
            word = code[j + 1:i + 1]
            k = j
            while k >= 0 and code[k].isspace():
                k -= 1
            before = re.search(r"\bnew\s*$", code[max(0, j - 20):j + 1])
            if before:
                return max(0, j - 20) + before.start()
            if word in ("return", "case", "else", "throw"):
                return self.skip_space(i + 1)
            if k >= 0 and code[k] == ".":
                i = k - 1
                continue
            return j + 1

    def skip_space(self, i):
        while i < len(self.code) and self.code[i].isspace():
            i += 1
        return i

    def statement(self, at):
        """(start, end) of the statement around a position, the semicolon included. None in odd places."""
        code, depth, i = self.code, 0, at
        while i < len(code):
            c = code[i]
            if c in PAIRS:
                depth += 1
            elif c in BACK:
                depth -= 1
                if depth < 0:
                    return None
            elif c == ";" and depth == 0:
                break
            i += 1
        else:
            return None
        end, i, depth = i + 1, at - 1, 0
        while i >= 0:
            c = code[i]
            if c in BACK:
                if c == "}" and depth == 0:
                    break
                depth += 1
            elif c in PAIRS:
                if depth == 0:
                    if c == "{":
                        break
                    return None
                depth -= 1
            elif c == ";" and depth == 0:
                break
            i -= 1
        return self.skip_space(i + 1), end

    # --- edits
    def replace(self, start, end, new):
        self.text = self._text[:start] + new + self._text[end:]

    def drop_lines(self, start, end):
        """Take a statement out, and its line if nothing else is on it."""
        text = self._text
        a = text.rfind("\n", 0, start) + 1
        b = text.find("\n", end)
        b = len(text) if b < 0 else b
        if not text[a:start].strip() and not text[end:b].strip():
            self.text = text[:a] + text[b + 1:]
        else:
            self.text = text[:start] + text[end:].lstrip(" ")

    def sub(self, pattern, new, flags=0):
        """re.sub that only finds code, never strings or comments. 'new' may be a function of the match."""
        count, pos = 0, 0
        rx = re.compile(pattern, flags)
        while True:
            m = rx.search(self.code, pos)
            if not m:
                return count
            if callable(new):
                put = new(m)
            else:
                real = [self._text[m.start(g):m.end(g)] if m.group(g) is not None else "" for g in range(rx.groups + 1)]
                put = re.sub(r"\\(\d)", lambda g: real[int(g.group(1))], new)
            if put is None:
                pos = max(m.end(), pos + 1)
                continue
            self.replace(m.start(), m.end(), put)
            pos = m.start() + len(put)
            if m.end() == m.start():
                pos += 1
            count += 1

    def calls(self, pattern, change):
        """For each call that matches (the pattern ends in front of the bracket) run change(call). It returns None or (start, end, new)."""
        rx, pos, count = re.compile(pattern + r"\s*\("), 0, 0
        while True:
            m = rx.search(self.code, pos)
            if not m:
                return count
            pos = m.start() + 1
            call = Call(self, m, m.end() - 1)
            if call.close is None:
                continue
            put = change(call)
            if put:
                self.replace(*put)
                count += 1

    # --- what is declared
    def scopes(self, kind):
        """(name, start, end) for every parameter of a type, of methods and of lambdas, with the body it is seen in."""
        out = []
        for m in self.methods():
            if m.body is not None:
                out += [(n, m.body, m.end + 1) for t, n in m.params if re.fullmatch(kind, t)]
        for m in re.finditer(r"\(\s*(?:final\s+)?(%s)(?:\s*<[^()]*>)?\s+(\w+)\s*\)\s*->\s*" % kind, self.code):
            i, depth = m.end(), 0
            if self.code[i:i + 1] == "{":
                end = self.closing(i) + 1
            else:
                end = i
                while end < len(self.code) and not (depth == 0 and self.code[end] in "),;"):
                    depth += {"(": 1, "[": 1, "{": 1, ")": -1, "]": -1, "}": -1}.get(self.code[end], 0)
                    end += 1
            out.append((m.group(m.lastindex), i, end))
        return sorted(out, key=lambda x: -x[1])

    def sub_in(self, kind, pattern, new):
        """Replaces inside the bodies that see a parameter of this type. $ in both texts is its name."""
        n = 0
        for name, start, end in self.scopes(kind):
            part = Source(self._text[start:end])
            k = part.sub(pattern.replace("$", r"\b%s\b" % name), new.replace("$", name) if isinstance(new, str) else new)
            if k:
                self.replace(start, end, part.text)
                n += k
        return n

    def types(self):
        found = {}
        for m in re.finditer(r"(?<![\w.])((?:[a-z]\w*\.)*[A-Z][\w.]*)((?:<[^;(){}=]*>)?(?:\[\])*)\s+(\w+)\s*(?=[=;,):&|?])", self.code):
            if m.group(1) in ("return",):
                continue
            found.setdefault(m.group(3), set()).add(m.group(1).split(".")[-1] + m.group(2).replace(" ", ""))
        return found

    def methods(self):
        code, out = self.code, []
        rx = re.compile(r"(?:(?<=[;{}])|\A)\s*((?:@[\w.]+(?:\s*\([^()]*(?:\([^()]*\)[^()]*)*\))?\s*)*)((?:(?:public|protected|private|static|final|abstract|synchronized|default)\s+)*)"
                        r"(<[^>{};()]*(?:<[^>]*>[^>{};()]*)*>\s*)?((?:[\w.$]+(?:\s*<[^;{}()=]*>)?(?:\[\])*\s+)?)(\w+)\s*\(")
        pos = 0
        while True:
            m = rx.search(code, pos)
            if not m:
                return out
            pos = m.end() - 1 if m.end() - 1 > pos else m.end()
            name = m.group(5)
            if name in CONTROL or (m.group(4).split() or [""])[0] in CONTROL:
                continue
            open_at = m.end() - 1
            close = self.closing(open_at)
            if close is None:
                continue
            tail = re.match(r"\s*(?:throws\s+[\w.,\s]+)?([{;])", code[close + 1:])
            if not tail or (tail.group(1) == ";" and not (m.group(4) and ("abstract" in m.group(2) or re.search(r"\binterface\b", code)))):
                continue
            if not m.group(4) and not name[:1].isupper():
                continue
            params = []
            for a, b in self.split(open_at + 1, close):
                p = re.match(r"\s*((?:(?:final|@[\w.]+(?:\([^()]*\))?)\s+)*)(.+?)\s+(\w+)\s*$", code[a:b], re.S)
                if p:
                    params.append((re.sub(r"\s+", " ", p.group(2).strip()), p.group(3)))
                else:
                    params.append((code[a:b].strip(), ""))
            body = close + 1 + tail.end(1) - 1
            start = m.start() + len(m.group(0)) - len(m.group(0).lstrip())
            out.append(Method(name=name, start=start, annotations=m.group(1), modifiers=m.group(2), type=m.group(4).strip(), open=open_at, close=close,
                              name_at=m.start(5), type_at=m.start(4), mods_at=m.start(2), params=params, body=body if tail.group(1) == "{" else None,
                              end=self.closing(body) if tail.group(1) == "{" else body))

    def method_at(self, at):
        best = None
        for m in self.methods():
            if m.body is not None and m.start <= at <= (m.end or 0) and (best is None or m.start > best.start):
                best = m
        return best

    def classes(self):
        out = []
        for m in re.finditer(r"\b(class|interface|enum|record)\s+(\w+)((?:[^{;()]|\([^)]*\))*)\{", self.code):
            if re.search(r"[.\w]$", self.code[:m.start()].rstrip()[-1:] or " ") and self.code[:m.start()].rstrip()[-1:] == ".":
                continue
            ext = re.search(r"\bextends\s+([\w.]+)", m.group(3)) if m.group(1) != "interface" else None
            out.append(Method(kind=m.group(1), name=m.group(2), head=m.group(3), start=m.start(), open=m.end() - 1, end=self.closing(m.end() - 1),
                              extends=ext.group(1).split(".")[-1] if ext else None))
        return out

    def class_at(self, at):
        best = None
        for c in self.classes():
            if c.open <= at <= (c.end or 0) and (best is None or c.open > best.open):
                best = c
        return best

    # --- imports
    def imports(self):
        return {m.group(2).split(".")[-1]: m.group(2) for m in re.finditer(r"^\s*import\s+(static\s+)?([\w.]+(?:\.\*)?)\s*;", self.code, re.M) if not m.group(1)}

    def package(self):
        m = re.search(r"^\s*package\s+([\w.]+)\s*;", self.code, re.M)
        return m.group(1) if m else ""

    def add_import(self, name):
        simple = name.split(".")[-1]
        have = self.imports()
        if have.get(simple) == name or name.rsplit(".", 1)[0] == self.package() or name.rsplit(".", 1)[0] + ".*" in re.findall(r"import\s+([\w.*]+)\s*;", self.code):
            return
        if simple in have:
            return
        spots = list(re.finditer(r"^[ \t]*import\s+(?!static)[\w.*]+\s*;[^\n]*\n", self.code, re.M))
        line = "import " + name + ";\n"
        for m in spots:
            other = re.search(r"import\s+([\w.*]+)", m.group(0)).group(1)
            if other > name and other.split(".")[0] == name.split(".")[0]:
                self.replace(m.start(), m.start(), line)
                return
        if spots:
            self.replace(spots[-1].end(), spots[-1].end(), line)
        else:
            m = re.search(r"^\s*package\s+[\w.]+\s*;[^\n]*\n", self.code, re.M)
            at = m.end() if m else 0
            self.replace(at, at, "\n" + line)

    def drop_import(self, name):
        m = re.search(r"^[ \t]*import\s+" + re.escape(name) + r"\s*;[^\n]*\n?", self.code, re.M)
        if m:
            self.replace(m.start(), m.end(), "")

    def used(self, simple):
        body = re.sub(r"(?m)^\s*(?:import|package)\s[^;]*;", lambda m: " " * len(m.group(0)), self.code)
        return re.search(r"(?<![\w$.])" + re.escape(simple) + r"(?![\w$])", body) is not None or re.search(r"\{@link\s+" + re.escape(simple) + r"\b", self._text) is not None
