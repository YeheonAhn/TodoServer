const state = {
    token: localStorage.getItem('todo-token'),
    user: null,
    selectedPostId: null,
    currentPage: 0,
    activeTab: 'board'
};

const apiBase = '/api';

const els = {
    loginOpenButton: document.getElementById('login-open-button'),
    signupOpenButton: document.getElementById('signup-open-button'),
    loginModal: document.getElementById('login-modal'),
    signupModal: document.getElementById('signup-modal'),
    stateSession: document.getElementById('state-session'),
    stateRole: document.getElementById('state-role'),
    stateEmail: document.getElementById('state-email'),
    loginForm: document.getElementById('login-form'),
    signupForm: document.getElementById('signup-form'),
    loginEmail: document.getElementById('login-email'),
    loginPassword: document.getElementById('login-password'),
    signupEmail: document.getElementById('signup-email'),
    signupPassword: document.getElementById('signup-password'),
    signupNickname: document.getElementById('signup-nickname'),
    toast: document.getElementById('toast'),
    boardTab: document.getElementById('board-tab'),
    todoTab: document.getElementById('todo-tab'),
    tabButtons: document.querySelectorAll('[data-tab]'),
    postTableBody: document.getElementById('post-table-body'),
    postPagination: document.getElementById('post-pagination'),
    detailSection: document.getElementById('post-detail-section'),
    detailTitle: document.getElementById('detail-title'),
    detailMeta: document.getElementById('detail-meta'),
    detailContent: document.getElementById('detail-content'),
    commentList: document.getElementById('comment-list'),
    commentForm: document.getElementById('comment-form'),
    commentContent: document.getElementById('comment-content'),
    postForm: document.getElementById('post-form'),
    postId: document.getElementById('post-id'),
    postTitle: document.getElementById('post-title'),
    postContent: document.getElementById('post-content'),
    postSubmitButton: document.getElementById('post-submit-button'),
    deletePostButton: document.getElementById('delete-post-button'),
    loadEditTarget: document.getElementById('load-edit-target'),
    searchForm: document.getElementById('search-form'),
    searchTitle: document.getElementById('search-title'),
    searchWriter: document.getElementById('search-writer'),
    refreshPosts: document.getElementById('refresh-posts'),
    newPostButton: document.getElementById('new-post-button'),
    todoForm: document.getElementById('todo-form'),
    todoTitle: document.getElementById('todo-title'),
    todoContent: document.getElementById('todo-content'),
    todoList: document.getElementById('todo-list'),
    refreshTodos: document.getElementById('refresh-todos'),
    scrollBoard: document.getElementById('scroll-board')
};

function decodeToken(token) {
    try {
        const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        return JSON.parse(decodeURIComponent(escape(window.atob(payload))));
    } catch {
        return null;
    }
}

function showToast(message) {
    els.toast.textContent = message;
    els.toast.classList.remove('hidden');
    clearTimeout(showToast.timer);
    showToast.timer = setTimeout(() => els.toast.classList.add('hidden'), 2400);
}

async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
    if (state.token) {
        headers.Authorization = `Bearer ${state.token}`;
    }
    const response = await fetch(`${apiBase}${path}`, { ...options, headers });
    const contentType = response.headers.get('content-type') || '';
    const payload = contentType.includes('application/json') ? await response.json() : null;
    if (!response.ok) {
        throw new Error(payload?.message || '요청 처리에 실패했습니다.');
    }
    return payload;
}

function openModal(type) {
    if (type === 'login') {
        els.loginModal.classList.remove('hidden');
    } else {
        els.signupModal.classList.remove('hidden');
    }
}

function closeModal(type) {
    if (type === 'login') {
        els.loginModal.classList.add('hidden');
    } else {
        els.signupModal.classList.add('hidden');
    }
}

function syncSession(token) {
    state.token = token;
    localStorage.setItem('todo-token', token);
    state.user = decodeToken(token);
    renderSession();
}

function clearSession() {
    state.token = null;
    state.user = null;
    localStorage.removeItem('todo-token');
    state.selectedPostId = null;
    renderSession();
    renderTodoList([]);
}

function renderSession() {
    if (state.user) {
        els.stateSession.textContent = `${state.user.nickname}님 환영합니다`;
        els.stateRole.textContent = state.user.role === 'ROLE_ADMIN' ? '관리자' : '일반 사용자';
        els.stateEmail.textContent = state.user.email;
        els.loginOpenButton.textContent = '로그아웃';
        els.signupOpenButton.classList.add('hidden');
    } else {
        els.stateSession.textContent = '로그인이 필요합니다';
        els.stateRole.textContent = '미로그인';
        els.stateEmail.textContent = '-';
        els.loginOpenButton.textContent = '로그인';
        els.signupOpenButton.classList.remove('hidden');
    }
}

function setMainTab(tab) {
    state.activeTab = tab;
    els.tabButtons.forEach(button => {
        button.classList.toggle('active', button.dataset.tab === tab);
    });
    els.boardTab.classList.toggle('hidden', tab !== 'board');
    els.todoTab.classList.toggle('hidden', tab !== 'todo');
}

function formatDate(value) {
    return value ? new Date(value).toLocaleString('ko-KR', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
    }) : '-';
}

function canEditPost(post) {
    if (!state.user) return false;
    return state.user.role === 'ROLE_ADMIN' || state.user.nickname === post.writerName;
}

function setPostForm(post) {
    if (!post) {
        els.postId.value = '';
        els.postTitle.value = '';
        els.postContent.value = '';
        els.postSubmitButton.textContent = '글 등록';
        return;
    }
    els.postId.value = post.id;
    els.postTitle.value = post.title;
    els.postContent.value = post.content;
    els.postSubmitButton.textContent = '글 수정';
}

function openNewPostForm() {
    state.selectedPostId = null;
    setPostForm(null);
    els.detailSection.classList.remove('hidden');
    els.detailTitle.textContent = '새 게시글 작성';
    els.detailMeta.textContent = '제목과 내용을 입력한 뒤 글 등록을 누르세요.';
    els.detailContent.textContent = '게시글을 새로 작성하는 화면입니다.';
    els.commentList.innerHTML = '';
    els.deletePostButton.classList.add('hidden');
    els.postForm.scrollIntoView({ behavior: 'smooth', block: 'start' });
}

function renderComments(comments) {
    els.commentList.innerHTML = '';
    if (!comments || comments.length === 0) {
        els.commentList.innerHTML = '<div class="comment-item">아직 댓글이 없습니다. 첫 댓글을 남겨보세요.</div>';
        return;
    }
    comments.forEach(comment => {
        const item = document.createElement('div');
        item.className = 'comment-item';
        item.innerHTML = `
            <div class="meta">
                <strong>${comment.writerName}</strong>
                <span>${formatDate(comment.createdAt)}</span>
            </div>
            <div class="content">${comment.content}</div>
        `;
        els.commentList.appendChild(item);
    });
}

function renderPostDetail(post) {
    els.detailSection.classList.remove('hidden');
    els.detailTitle.textContent = post.title;
    els.detailMeta.textContent = `${post.writerName} · 조회 ${post.viewCount}회 · ${formatDate(post.createdAt)}`;
    els.detailContent.textContent = post.content;
    renderComments(post.comments);
    state.selectedPostId = post.id;
    setPostForm(post);
    els.deletePostButton.classList.toggle('hidden', !canEditPost(post));
}

function renderPostTable(pageResponse) {
    els.postTableBody.innerHTML = '';
    pageResponse.content.forEach((post, index) => {
        const row = document.createElement('tr');
        row.innerHTML = `
            <td>${pageResponse.page * pageResponse.size + index + 1}</td>
            <td><span class="board-title" data-post-id="${post.id}">${post.title}</span></td>
            <td>${post.writerName}</td>
            <td>${post.viewCount}</td>
            <td>${formatDate(post.createdAt)}</td>
        `;
        els.postTableBody.appendChild(row);
    });
    document.querySelectorAll('[data-post-id]').forEach(button => {
        button.addEventListener('click', () => loadPostDetail(button.dataset.postId));
    });
}

function renderPagination(totalPages) {
    els.postPagination.innerHTML = '';
    if (totalPages <= 1) return;
    for (let page = 0; page < totalPages; page += 1) {
        const button = document.createElement('button');
        button.textContent = page + 1;
        button.classList.toggle('active', page === state.currentPage);
        button.addEventListener('click', () => loadPosts(page));
        els.postPagination.appendChild(button);
    }
}

function renderTodoList(todos) {
    els.todoList.innerHTML = '';
    if (!todos || todos.length === 0) {
        els.todoList.innerHTML = '<div class="todo-item">등록된 Todo가 없습니다.</div>';
        return;
    }
    todos.forEach(todo => {
        const item = document.createElement('div');
        item.className = `todo-item ${todo.completed ? 'done' : ''}`;
        item.innerHTML = `
            <div class="meta">
                <strong>${todo.completed ? '완료' : '진행 중'} · ${todo.title}</strong>
                <span>${formatDate(todo.createdAt)}</span>
            </div>
            <div class="content">${todo.content}</div>
            <div class="todo-actions">
                <button class="ghost-button small" data-toggle-todo="${todo.id}">${todo.completed ? '미완료로 변경' : '완료로 변경'}</button>
                <button class="danger-button small" data-delete-todo="${todo.id}">삭제</button>
            </div>
        `;
        els.todoList.appendChild(item);
    });
    document.querySelectorAll('[data-toggle-todo]').forEach(button => {
        button.addEventListener('click', () => toggleTodo(button.dataset.toggleTodo));
    });
    document.querySelectorAll('[data-delete-todo]').forEach(button => {
        button.addEventListener('click', () => deleteTodo(button.dataset.deleteTodo));
    });
}

async function loadPosts(page = 0) {
    state.currentPage = page;
    const title = els.searchTitle.value.trim();
    const writer = els.searchWriter.value.trim();
    const data = await api(`/posts?page=${page}&size=8&sort=createdAt,desc&title=${encodeURIComponent(title)}&writer=${encodeURIComponent(writer)}`);
    renderPostTable(data);
    renderPagination(data.totalPages);
    if (data.content.length > 0 && !state.selectedPostId) {
        await loadPostDetail(data.content[0].id);
    }
}

async function loadPostDetail(postId) {
    const post = await api(`/posts/${postId}`);
    renderPostDetail(post);
}

async function loadTodos() {
    if (!state.token) {
        renderTodoList([]);
        return;
    }
    const todos = await api('/todos');
    renderTodoList(todos);
}

async function submitLogin(event) {
    event.preventDefault();
    const response = await api('/auth/login', {
        method: 'POST',
        body: JSON.stringify({
            email: els.loginEmail.value.trim(),
            password: els.loginPassword.value.trim()
        })
    });
    syncSession(response.accessToken);
    closeModal('login');
    showToast('로그인되었습니다.');
    await loadPosts(state.currentPage);
    await loadTodos();
}

async function submitSignup(event) {
    event.preventDefault();
    const response = await api('/auth/signup', {
        method: 'POST',
        body: JSON.stringify({
            email: els.signupEmail.value.trim(),
            password: els.signupPassword.value.trim(),
            nickname: els.signupNickname.value.trim()
        })
    });
    showToast(`${response.nickname}님, 회원가입이 완료되었습니다.`);
    closeModal('signup');
}

async function createOrUpdatePost(event) {
    event.preventDefault();
    const payload = {
        title: els.postTitle.value.trim(),
        content: els.postContent.value.trim()
    };
    const isEdit = Boolean(els.postId.value);
    const result = await api(isEdit ? `/posts/${els.postId.value}` : '/posts', {
        method: isEdit ? 'PUT' : 'POST',
        body: JSON.stringify(payload)
    });
    showToast(isEdit ? '게시글이 수정되었습니다.' : '게시글이 등록되었습니다.');
    setPostForm(null);
    state.selectedPostId = result.id;
    await loadPosts(state.currentPage);
    await loadPostDetail(result.id);
}

async function submitComment(event) {
    event.preventDefault();
    if (!state.selectedPostId) {
        showToast('먼저 게시글을 선택해주세요.');
        return;
    }
    await api(`/posts/${state.selectedPostId}/comments`, {
        method: 'POST',
        body: JSON.stringify({ content: els.commentContent.value.trim() })
    });
    els.commentContent.value = '';
    await loadPostDetail(state.selectedPostId);
    showToast('댓글이 등록되었습니다.');
}

async function deleteCurrentPost() {
    if (!state.selectedPostId) return;
    if (!confirm('정말 삭제하시겠습니까?')) return;
    await api(`/posts/${state.selectedPostId}`, { method: 'DELETE' });
    showToast('게시글이 삭제되었습니다.');
    state.selectedPostId = null;
    setPostForm(null);
    els.detailSection.classList.add('hidden');
    await loadPosts(state.currentPage);
}

async function createTodo(event) {
    event.preventDefault();
    await api('/todos', {
        method: 'POST',
        body: JSON.stringify({
            title: els.todoTitle.value.trim(),
            content: els.todoContent.value.trim()
        })
    });
    els.todoForm.reset();
    showToast('Todo가 추가되었습니다.');
    await loadTodos();
}

async function toggleTodo(todoId) {
    const button = [...document.querySelectorAll('[data-toggle-todo]')]
        .find(item => item.dataset.toggleTodo === todoId);
    const completed = button?.textContent.includes('미완료로 변경');
    await api(`/todos/${todoId}/completed?completed=${completed}`, { method: 'PATCH' });
    await loadTodos();
}

async function deleteTodo(todoId) {
    if (!confirm('Todo를 삭제하시겠습니까?')) return;
    await api(`/todos/${todoId}`, { method: 'DELETE' });
    showToast('Todo가 삭제되었습니다.');
    await loadTodos();
}

function bindEvents() {
    els.loginOpenButton.addEventListener('click', () => {
        if (state.user) {
            clearSession();
            showToast('로그아웃되었습니다.');
            return;
        }
        openModal('login');
    });
    els.signupOpenButton.addEventListener('click', () => openModal('signup'));
    document.querySelectorAll('[data-close-modal]').forEach(button => {
        button.addEventListener('click', () => closeModal(button.dataset.closeModal));
    });
    els.loginForm.addEventListener('submit', submitLogin);
    els.signupForm.addEventListener('submit', submitSignup);
    els.tabButtons.forEach(button => {
        button.addEventListener('click', () => setMainTab(button.dataset.tab));
    });
    els.scrollBoard.addEventListener('click', () => {
        setMainTab('board');
        document.querySelector('.content-panel').scrollIntoView({ behavior: 'smooth', block: 'start' });
    });
    els.searchForm.addEventListener('submit', async event => {
        event.preventDefault();
        await loadPosts(0);
    });
    els.refreshPosts.addEventListener('click', () => loadPosts(state.currentPage));
    els.newPostButton.addEventListener('click', () => {
        if (!state.user) {
            showToast('게시글을 작성하려면 먼저 로그인해주세요.');
            openModal('login');
            return;
        }
        openNewPostForm();
    });
    els.refreshTodos.addEventListener('click', loadTodos);
    els.postForm.addEventListener('submit', createOrUpdatePost);
    els.commentForm.addEventListener('submit', submitComment);
    els.deletePostButton.addEventListener('click', deleteCurrentPost);
    els.todoForm.addEventListener('submit', createTodo);
    els.loadEditTarget.addEventListener('click', () => {
        if (!state.selectedPostId) {
            showToast('먼저 게시글을 선택하세요.');
            return;
        }
        els.postForm.scrollIntoView({ behavior: 'smooth', block: 'center' });
    });
}

async function bootstrap() {
    bindEvents();
    setMainTab('board');
    if (state.token) {
        state.user = decodeToken(state.token);
    }
    renderSession();
    await loadPosts();
    await loadTodos();
}

bootstrap().catch(error => {
    console.error(error);
    showToast(error.message);
});
