/* ═══════════════════════════════════════════════════
   app.js  –  Stack Implementation Interactive Web App
═══════════════════════════════════════════════════ */

'use strict';

// ─────────────────────────────────────────────────────
// ① TAB NAVIGATION
// ─────────────────────────────────────────────────────
function setTabTheme(theme) {
  const validThemes = ['array', 'linked', 'expr', 'undoredo'];
  const activeTheme = validThemes.includes(theme) ? theme : 'array';

  document.body.classList.remove(...validThemes.map(name => `theme-${name}`));
  document.body.classList.add(`theme-${activeTheme}`);
}

document.querySelectorAll('.tab-btn').forEach(btn => {
  btn.addEventListener('click', () => {
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelectorAll('.tab-panel').forEach(p => p.classList.remove('active'));
    btn.classList.add('active');
    document.getElementById('tab-' + btn.dataset.tab).classList.add('active');
    setTabTheme(btn.dataset.tab);
  });
});

setTabTheme(document.querySelector('.tab-btn.active')?.dataset.tab || 'array');

// ─────────────────────────────────────────────────────
// ② EXAMPLE CHIPS  →  fill target input on click
// ─────────────────────────────────────────────────────
document.querySelectorAll('.example-chip').forEach(chip => {
  chip.addEventListener('click', () => {
    const target = document.getElementById(chip.dataset.target);
    if (target) { target.value = chip.textContent; target.focus(); }
  });
});

// ─────────────────────────────────────────────────────
// HELPER UTILITIES
// ─────────────────────────────────────────────────────
function log(boxId, msg, type = 'info') {
  const box = document.getElementById(boxId);
  const entry = document.createElement('div');
  entry.className = `log-entry ${type}`;
  const ts = new Date().toLocaleTimeString('en-US', { hour12: false });
  entry.textContent = `[${ts}] ${msg}`;
  box.prepend(entry);          // newest on top
}

function updateInfoChip(id, text, highlight = false) {
  const el = document.getElementById(id);
  if (!el) return;
  el.textContent = text;
  el.classList.toggle('highlight', highlight);
}

// ─────────────────────────────────────────────────────
// ③  ARRAY STACK  (JavaScript implementation)
// ─────────────────────────────────────────────────────
class ArrayStack {
  constructor(capacity) {
    this.capacity = capacity;
    this.data = [];
  }
  push(val) {
    if (this.isFull()) throw new Error(`Stack Overflow! Cannot push ${val}. Stack is full (capacity = ${this.capacity}).`);
    this.data.push(val);
  }
  pop() {
    if (this.isEmpty()) throw new Error('Stack Underflow! Cannot pop from an empty stack.');
    return this.data.pop();
  }
  peek() {
    if (this.isEmpty()) throw new Error('Stack is empty — nothing to peek.');
    return this.data[this.data.length - 1];
  }
  isEmpty() { return this.data.length === 0; }
  isFull()  { return this.data.length >= this.capacity; }
  size()    { return this.data.length; }
  clear()   { this.data = []; }
}

let arrStack = new ArrayStack(5);

function renderArrayStack() {
  const vis = document.getElementById('arr-stack-vis');
  vis.innerHTML = '';

  if (arrStack.isEmpty()) {
    vis.innerHTML = '<div class="stack-empty-msg">Stack is empty</div>';
  } else {
    // Items displayed top → bottom (top is last in array → visually first)
    [...arrStack.data].reverse().forEach((val, idx) => {
      const item = document.createElement('div');
      item.className = 'stack-item' + (idx === 0 ? ' is-top' : '');
      item.innerHTML = `
        <span class="stack-index">[${arrStack.data.length - 1 - idx}]</span>
        <span>${val}</span>
        ${idx === 0 ? '<span class="top-label">TOP</span>' : '<span></span>'}
      `;
      vis.appendChild(item);
    });
  }

  const s = arrStack;
  updateInfoChip('arr-size-chip',  `Size: ${s.size()} / ${s.capacity}`, s.size() > 0);
  updateInfoChip('arr-peek-chip',  s.isEmpty() ? 'Top: —' : `Top: ${s.peek()}`, !s.isEmpty());
  updateInfoChip('arr-full-chip',  `Full: ${s.isFull() ? 'Yes ⚠' : 'No'}`, s.isFull());
  updateInfoChip('arr-empty-chip', `Empty: ${s.isEmpty() ? 'Yes' : 'No'}`, !s.isEmpty());
}

// Init
document.getElementById('arr-init-btn').addEventListener('click', () => {
  const cap = parseInt(document.getElementById('arr-capacity').value) || 5;
  arrStack = new ArrayStack(cap);
  renderArrayStack();
  log('arr-log', `Stack initialized with capacity = ${cap}`, 'info');
});

// Push
document.getElementById('arr-push-btn').addEventListener('click', () => {
  const val = document.getElementById('arr-value').value.trim();
  if (val === '' || isNaN(val)) { log('arr-log', 'Enter a valid integer.', 'warn'); return; }
  try {
    arrStack.push(Number(val));
    renderArrayStack();
    log('arr-log', `Pushed: ${val}  |  Size: ${arrStack.size()}/${arrStack.capacity}`, 'success');
    document.getElementById('arr-value').value = '';
  } catch (e) { log('arr-log', e.message, 'error'); }
});

// Pop
document.getElementById('arr-pop-btn').addEventListener('click', () => {
  try {
    const val = arrStack.pop();
    renderArrayStack();
    log('arr-log', `Popped: ${val}  |  Size: ${arrStack.size()}/${arrStack.capacity}`, 'warn');
  } catch (e) { log('arr-log', e.message, 'error'); }
});

// Peek
document.getElementById('arr-peek-btn').addEventListener('click', () => {
  try {
    log('arr-log', `Peek (top) = ${arrStack.peek()}`, 'info');
  } catch (e) { log('arr-log', e.message, 'error'); }
});

// Clear
document.getElementById('arr-clear-btn').addEventListener('click', () => {
  arrStack.clear();
  renderArrayStack();
  log('arr-log', 'Stack cleared.', 'warn');
});

// Enter key on input
document.getElementById('arr-value').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('arr-push-btn').click();
});

renderArrayStack();

// ─────────────────────────────────────────────────────
// ④  LINKED STACK  (JavaScript implementation)
// ─────────────────────────────────────────────────────
class LinkedStack {
  constructor() { this.head = null; this._size = 0; }

  push(val) {
    this.head = { data: val, next: this.head };
    this._size++;
  }
  pop() {
    if (!this.head) throw new Error('Stack Underflow! Cannot pop from an empty stack.');
    const val = this.head.data;
    this.head = this.head.next;
    this._size--;
    return val;
  }
  peek() {
    if (!this.head) throw new Error('Stack is empty — nothing to peek.');
    return this.head.data;
  }
  isEmpty() { return this.head === null; }
  size()    { return this._size; }
  clear()   { this.head = null; this._size = 0; }
  toArray() {
    const arr = [];
    let cur = this.head;
    while (cur) { arr.push(cur.data); cur = cur.next; }
    return arr;
  }
}

const lnkStack = new LinkedStack();

function renderLinkedStack() {
  const vis = document.getElementById('lnk-stack-vis');
  vis.innerHTML = '';

  if (lnkStack.isEmpty()) {
    vis.innerHTML = '<div class="stack-empty-msg">Stack is empty</div>';
  } else {
    const items = lnkStack.toArray();
    items.forEach((val, idx) => {
      const wrap = document.createElement('div');
      wrap.className = 'node-item';

      const box = document.createElement('div');
      box.className = 'node-box' + (idx === 0 ? ' is-top' : '');
      box.innerHTML = `
        <span>${val}</span>
        <span style="display:flex;gap:10px;align-items:center">
          ${idx === 0 ? '<span class="top-label">TOP</span>' : ''}
          <span style="font-size:0.65rem;color:#4a5568">next →</span>
        </span>
      `;
      wrap.appendChild(box);
      vis.appendChild(wrap);

      // Arrow between nodes
      if (idx < items.length - 1) {
        const arrow = document.createElement('div');
        arrow.className = 'node-arrow';
        arrow.textContent = '↓';
        vis.appendChild(arrow);
      }
    });

    // NULL terminator
    const nullEl = document.createElement('div');
    nullEl.className = 'node-null';
    nullEl.textContent = 'NULL';
    vis.appendChild(nullEl);
  }

  updateInfoChip('lnk-size-chip',  `Size: ${lnkStack.size()}`, lnkStack.size() > 0);
  updateInfoChip('lnk-peek-chip',  lnkStack.isEmpty() ? 'Top: —' : `Top: ${lnkStack.peek()}`, !lnkStack.isEmpty());
  updateInfoChip('lnk-empty-chip', `Empty: ${lnkStack.isEmpty() ? 'Yes' : 'No'}`, !lnkStack.isEmpty());
}

document.getElementById('lnk-push-btn').addEventListener('click', () => {
  const val = document.getElementById('lnk-value').value.trim();
  if (val === '' || isNaN(val)) { log('lnk-log', 'Enter a valid integer.', 'warn'); return; }
  lnkStack.push(Number(val));
  renderLinkedStack();
  log('lnk-log', `Pushed: ${val}  |  Size: ${lnkStack.size()}`, 'success');
  document.getElementById('lnk-value').value = '';
});

document.getElementById('lnk-pop-btn').addEventListener('click', () => {
  try {
    const val = lnkStack.pop();
    renderLinkedStack();
    log('lnk-log', `Popped: ${val}  |  Size: ${lnkStack.size()}`, 'warn');
  } catch (e) { log('lnk-log', e.message, 'error'); }
});

document.getElementById('lnk-peek-btn').addEventListener('click', () => {
  try {
    log('lnk-log', `Peek (top) = ${lnkStack.peek()}`, 'info');
  } catch (e) { log('lnk-log', e.message, 'error'); }
});

document.getElementById('lnk-clear-btn').addEventListener('click', () => {
  lnkStack.clear();
  renderLinkedStack();
  log('lnk-log', 'Stack cleared.', 'warn');
});

document.getElementById('lnk-value').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('lnk-push-btn').click();
});

renderLinkedStack();

// ─────────────────────────────────────────────────────
// ⑤  EXPRESSION EVALUATOR
// ─────────────────────────────────────────────────────

function precedence(op) {
  if (op === '+' || op === '-') return 1;
  if (op === '*' || op === '/') return 2;
  if (op === '^')               return 3;
  return -1;
}

function isOperator(ch) { return '+-*/^'.includes(ch); }

function infixToPostfix(infix) {
  const stack = [];
  const out   = [];
  let i = 0;
  while (i < infix.length) {
    const ch = infix[i];
    if (ch === ' ') { i++; continue; }

    if (!isNaN(ch) || (ch === '.' && i + 1 < infix.length && !isNaN(infix[i+1]))) {
      let num = '';
      while (i < infix.length && (!isNaN(infix[i]) || infix[i] === '.')) { num += infix[i++]; }
      out.push(num);
      continue;
    } else if (ch === '(') {
      stack.push(ch);
    } else if (ch === ')') {
      while (stack.length && stack[stack.length-1] !== '(') out.push(stack.pop());
      if (!stack.length) throw new Error('Mismatched parentheses');
      stack.pop();
    } else if (isOperator(ch)) {
      while (stack.length && stack[stack.length-1] !== '(' && isOperator(stack[stack.length-1]) &&
             (ch === '^' ? precedence(stack[stack.length-1]) > precedence(ch)
                         : precedence(stack[stack.length-1]) >= precedence(ch))) {
        out.push(stack.pop());
      }
      stack.push(ch);
    } else {
      throw new Error(`Unknown character: "${ch}"`);
    }
    i++;
  }
  while (stack.length) {
    if (stack[stack.length-1] === '(') throw new Error('Mismatched parentheses');
    out.push(stack.pop());
  }
  return out.join(' ');
}

function evalPostfix(postfix) {
  const stack = [];
  const tokens = postfix.split(/\s+/).filter(Boolean);
  for (const tok of tokens) {
    const num = parseFloat(tok);
    if (!isNaN(num)) {
      stack.push(num);
    } else {
      if (stack.length < 2) throw new Error('Invalid expression');
      const b = stack.pop(), a = stack.pop();
      if (tok === '+') stack.push(a + b);
      else if (tok === '-') stack.push(a - b);
      else if (tok === '*') stack.push(a * b);
      else if (tok === '/') {
        if (b === 0) throw new Error('Division by zero!');
        stack.push(a / b);
      } else if (tok === '^') stack.push(Math.pow(a, b));
      else throw new Error(`Unknown operator: ${tok}`);
    }
  }
  if (stack.length !== 1) throw new Error('Invalid expression');
  return stack[0];
}

function isBalanced(expr) {
  const stack = [];
  const pairs = { ')': '(', '}': '{', ']': '[' };
  for (const ch of expr) {
    if ('({['.includes(ch)) stack.push(ch);
    else if (')}'.includes(ch) || ch === ']') {
      if (!stack.length || stack[stack.length-1] !== pairs[ch]) return false;
      stack.pop();
    }
  }
  return stack.length === 0;
}

// --- Balanced Parentheses ---
document.getElementById('bal-check-btn').addEventListener('click', () => {
  const expr = document.getElementById('bal-input').value.trim();
  if (!expr) return;
  const ok = isBalanced(expr);
  const res = document.getElementById('bal-result');
  res.className = `result-box ${ok ? 'balanced' : 'unbalanced'}`;
  res.innerHTML = `<div class="result-label">${ok ? '✅ Balanced' : '❌ Unbalanced'}</div>
                   <div class="result-value">"${expr}"</div>
                   <div style="font-size:0.75rem;opacity:0.7;margin-top:4px">
                     ${ok ? 'All brackets are properly matched and closed.' : 'Brackets are not properly matched or closed.'}
                   </div>`;
});

document.getElementById('bal-input').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('bal-check-btn').click();
});

// --- Infix → Postfix ---
document.getElementById('inf-convert-btn').addEventListener('click', () => {
  const expr = document.getElementById('inf-input').value.trim();
  if (!expr) return;
  const res = document.getElementById('inf-result');
  try {
    const postfix = infixToPostfix(expr);
    res.className = 'result-box conversion';
    res.innerHTML = `<div class="result-label">Infix Expression</div>
                     <div style="margin-bottom:8px;opacity:0.8">${expr}</div>
                     <div class="result-label" style="margin-top:8px">Postfix (RPN)</div>
                     <div class="result-value">${postfix}</div>`;
  } catch (e) {
    res.className = 'result-box error';
    res.innerHTML = `<div class="result-label">Error</div><div>${e.message}</div>`;
  }
});

document.getElementById('inf-input').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('inf-convert-btn').click();
});

// --- Evaluate Infix ---
document.getElementById('eval-btn').addEventListener('click', () => {
  const expr = document.getElementById('eval-input').value.trim();
  if (!expr) return;
  const res = document.getElementById('eval-result');
  try {
    const postfix = infixToPostfix(expr);
    const result  = evalPostfix(postfix);
    res.className = 'result-box evaluation';
    res.innerHTML = `<div class="result-label">Expression</div>
                     <div style="margin-bottom:6px;opacity:0.8">${expr}</div>
                     <div class="result-label">Postfix</div>
                     <div style="margin-bottom:8px;opacity:0.8">${postfix}</div>
                     <div class="result-label">Result</div>
                     <div class="result-value">${expr} = ${result}</div>`;
  } catch (e) {
    res.className = 'result-box error';
    res.innerHTML = `<div class="result-label">Error</div><div>${e.message}</div>`;
  }
});

document.getElementById('eval-input').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('eval-btn').click();
});

// ─────────────────────────────────────────────────────
// ⑥  UNDO / REDO MANAGER
// ─────────────────────────────────────────────────────
const undoStack = [];
const redoStack = [];

function renderURStack(stackArr, visId, isUndo) {
  const vis = document.getElementById(visId);
  vis.innerHTML = '';
  if (!stackArr.length) {
    vis.innerHTML = '<div class="stack-empty-msg">Empty</div>';
    return;
  }
  [...stackArr].reverse().forEach((val, idx) => {
    const item = document.createElement('div');
    item.className = 'stack-item' + (idx === 0 ? ' is-top' : '');
    item.style.fontSize = '0.75rem';
    item.style.padding = '8px 12px';
    const color = isUndo ? 'var(--accent-blue)' : 'var(--accent-purple)';
    item.innerHTML = `
      <span style="color:${color}">${isUndo ? '↩' : '↪'}</span>
      <span style="flex:1;margin:0 8px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap">${val}</span>
      ${idx === 0 ? '<span class="top-label" style="font-size:0.55rem">TOP</span>' : '<span></span>'}
    `;
    vis.appendChild(item);
  });
}

function renderUndoRedo() {
  renderURStack(undoStack, 'ur-undo-vis', true);
  renderURStack(redoStack, 'ur-redo-vis', false);
  updateInfoChip('ur-undo-depth', `Undo depth: ${undoStack.length}`, undoStack.length > 0);
  updateInfoChip('ur-redo-depth', `Redo depth: ${redoStack.length}`, redoStack.length > 0);
}

document.getElementById('ur-perform-btn').addEventListener('click', () => {
  const action = document.getElementById('ur-action').value.trim();
  if (!action) { log('ur-log', 'Enter an action description.', 'warn'); return; }
  undoStack.push(action);
  redoStack.length = 0;   // clear redo history on new action
  renderUndoRedo();
  log('ur-log', `➕ Action: "${action}"`, 'success');
  document.getElementById('ur-action').value = '';
});

document.getElementById('ur-undo-btn').addEventListener('click', () => {
  if (!undoStack.length) { log('ur-log', '⚠ Nothing to undo.', 'warn'); return; }
  const action = undoStack.pop();
  redoStack.push(action);
  renderUndoRedo();
  log('ur-log', `↩ Undid: "${action}"`, 'info');
});

document.getElementById('ur-redo-btn').addEventListener('click', () => {
  if (!redoStack.length) { log('ur-log', '⚠ Nothing to redo.', 'warn'); return; }
  const action = redoStack.pop();
  undoStack.push(action);
  renderUndoRedo();
  log('ur-log', `↪ Redid: "${action}"`, 'info');
});

document.getElementById('ur-clear-btn').addEventListener('click', () => {
  undoStack.length = 0;
  redoStack.length = 0;
  renderUndoRedo();
  log('ur-log', '🗑 Reset all stacks.', 'warn');
});

document.getElementById('ur-action').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('ur-perform-btn').click();
});

renderUndoRedo();
