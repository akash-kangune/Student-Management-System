document.addEventListener('DOMContentLoaded', () => {
    // --- State ---
    let students = [];

    // --- DOM Elements ---
    const navDashboard = document.getElementById('nav-dashboard');
    const navStudents = document.getElementById('nav-students');
    const pageDashboard = document.getElementById('page-dashboard');
    const pageStudents = document.getElementById('page-students');
    
    const recentStudentsTableBody = document.querySelector('#recent-students-table tbody');
    const allStudentsTableBody = document.querySelector('#all-students-table tbody');
    const totalStudentsCount = document.getElementById('total-students-count');
    
    // Modal
    const modalOverlay = document.getElementById('add-student-modal');
    const btnAddStudent = document.getElementById('btn-add-student');
    const btnCloseModal = document.getElementById('btn-close-modal');
    const btnCancelModal = document.getElementById('btn-cancel-modal');
    const addStudentForm = document.getElementById('add-student-form');

    // --- Navigation ---
    navDashboard.addEventListener('click', (e) => {
        e.preventDefault();
        navDashboard.parentElement.classList.add('active');
        navStudents.parentElement.classList.remove('active');
        pageDashboard.classList.remove('hidden');
        pageStudents.classList.add('hidden');
    });

    navStudents.addEventListener('click', (e) => {
        e.preventDefault();
        navStudents.parentElement.classList.add('active');
        navDashboard.parentElement.classList.remove('active');
        pageStudents.classList.remove('hidden');
        pageDashboard.classList.add('hidden');
    });

    // --- Modal Logic ---
    function openModal() {
        modalOverlay.classList.add('active');
    }

    function closeModal() {
        modalOverlay.classList.remove('active');
        addStudentForm.reset();
    }

    btnAddStudent.addEventListener('click', openModal);
    btnCloseModal.addEventListener('click', closeModal);
    btnCancelModal.addEventListener('click', closeModal);

    // Close on outside click
    modalOverlay.addEventListener('click', (e) => {
        if (e.target === modalOverlay) closeModal();
    });

    // --- API Calls ---
    async function fetchStudents() {
        try {
            const response = await fetch('/api/students');
            if (!response.ok) throw new Error('Failed to fetch');
            students = await response.json();
            updateUI();
        } catch (error) {
            console.error("Error fetching students:", error);
            // Fallback for UI visualization if API is unreachable
            if (students.length === 0) {
                console.log("Using fallback data for preview");
            }
        }
    }

    async function addStudent(studentData) {
        try {
            const response = await fetch('/api/students', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(studentData)
            });
            
            if (!response.ok) throw new Error('Failed to add student');
            const newStudent = await response.json();
            students.push(newStudent);
            updateUI();
            closeModal();
        } catch (error) {
            console.error("Error saving student:", error);
            alert("Failed to save student. Make sure backend is running.");
        }
    }

    // --- UI Updates ---
    function updateUI() {
        // Update stats
        totalStudentsCount.textContent = students.length;

        // Render Recent (last 5)
        const recent = [...students].slice(-5).reverse();
        renderTable(recentStudentsTableBody, recent, false);

        // Render All
        renderTable(allStudentsTableBody, students, true);
    }

    function renderTable(tbodyElement, data, showActions) {
        tbodyElement.innerHTML = '';
        
        if (data.length === 0) {
            const colspan = showActions ? 4 : 3;
            tbodyElement.innerHTML = `<tr><td colspan="${colspan}" style="text-align:center; color:var(--text-secondary)">No students found</td></tr>`;
            return;
        }

        data.forEach(student => {
            const tr = document.createElement('tr');
            
            const badgeClass = student.result === 'Pass' ? 'badge-pass' : 'badge-fail';
            const progressHtml = `
                <div style="font-size: 0.9rem; font-weight: 500">${student.marks} / 100</div>
                <div class="progress-container">
                    <div class="progress-bar" style="width: ${student.progress}%"></div>
                </div>
                <div style="font-size: 0.75rem; color: var(--text-secondary); margin-top: 2px;">${student.progress}% Complete</div>
            `;

            let actionsHtml = showActions ? `
                <td>
                    <button class="btn-secondary" style="padding: 0.3rem 0.6rem; font-size: 0.8rem;">Edit</button>
                </td>
            ` : '';

            tr.innerHTML = `
                <td>
                    <div style="font-weight: 500">${escapeHTML(student.name)}</div>
                    ${showActions ? `<div style="font-size: 0.8rem; color: var(--text-secondary)">ID: ${student.id ? student.id.substring(0,8) : 'N/A'}</div>` : '<div style="font-size: 0.8rem; color: var(--text-secondary)">' + escapeHTML(student.email) + '</div>'}
                </td>
                <td><span class="course-badge">${escapeHTML(student.course)}</span></td>
                <td>${escapeHTML(student.stream)}</td>
                <td>${showActions ? progressHtml : `<div style="font-weight:600">${student.marks}/100</div>`}</td>
                <td><span class="${badgeClass}">${escapeHTML(student.result)}</span></td>
                ${actionsHtml}
            `;
            tbodyElement.appendChild(tr);
        });
    }

    // Simple HTML escaper
    function escapeHTML(str) {
        if (!str) return '';
        return str.replace(/[&<>'"]/g, 
            tag => ({
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                "'": '&#39;',
                '"': '&quot;'
            }[tag] || tag)
        );
    }

    // --- Form Submission ---
    addStudentForm.addEventListener('submit', (e) => {
        e.preventDefault();
        
        const name = document.getElementById('student-name').value;
        const email = document.getElementById('student-email').value;
        const course = document.getElementById('student-course').value;
        const stream = document.getElementById('student-stream').value;
        const marks = document.getElementById('student-marks').value;
        const progress = document.getElementById('student-progress').value;

        addStudent({ 
            name, 
            email, 
            course, 
            stream, 
            marks: String(marks), 
            progress: String(progress) 
        });
    });

    // Initialize
    fetchStudents();
});
