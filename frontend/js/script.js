// ===== CRM Lead Management System =====
// Global state management
const CRM = {
    leads: [],
    filteredLeads: [],
    currentPage: 1,
    itemsPerPage: 10,
    currentFilter: 'all',
    editingLeadId: null,

    // Initialize the application
    init() {
        this.loadLeads();
        this.setupEventListeners();
        this.updateDashboard();
        this.renderLeads();
    },

    // Load leads from localStorage
    loadLeads() {
        const stored = localStorage.getItem('crm_leads');
        this.leads = stored ? JSON.parse(stored) : [];
        this.applyFilter('all');
    },

    // Save leads to localStorage
    saveLeads() {
        localStorage.setItem('crm_leads', JSON.stringify(this.leads));
        this.updateDashboard();
    },

    // Setup all event listeners
    setupEventListeners() {
        // Add Lead Button
        const addLeadBtn = document.getElementById('addLeadBtn');
        if (addLeadBtn) {
            addLeadBtn.addEventListener('click', () => this.openModal());
        }

        // Modal Controls
        const modal = document.getElementById('leadModal');
        const closeBtn = document.getElementById('closeModal');
        const cancelBtn = document.getElementById('cancelBtn');
        const form = document.getElementById('leadForm');

        if (closeBtn) closeBtn.addEventListener('click', () => this.closeModal());
        if (cancelBtn) cancelBtn.addEventListener('click', () => this.closeModal());
        if (form) form.addEventListener('submit', (e) => this.handleFormSubmit(e));

        // Delete Button
        const deleteBtn = document.getElementById('deleteBtn');
        if (deleteBtn) {
            deleteBtn.addEventListener('click', () => this.openDeleteConfirm());
        }

        // Filter Buttons (Leads page)
        const filterBtns = document.querySelectorAll('.filter-btn');
        filterBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                document.querySelectorAll('.filter-btn').forEach(b => b.classList.remove('active'));
                e.target.classList.add('active');
                this.applyFilter(e.target.dataset.filter);
            });
        });

        // Search Box
        const searchBox = document.querySelector('.search-box');
        if (searchBox) {
            searchBox.addEventListener('input', (e) => this.handleSearch(e.target.value));
        }

        // Pagination (if on leads page)
        const prevPage = document.getElementById('prevPage');
        const nextPage = document.getElementById('nextPage');
        if (prevPage) prevPage.addEventListener('click', () => this.prevPage());
        if (nextPage) nextPage.addEventListener('click', () => this.nextPage());

        // Sortable Headers
        const sortHeaders = document.querySelectorAll('.sortable');
        sortHeaders.forEach(header => {
            header.addEventListener('click', () => this.sortLeads(header.dataset.sort));
        });

        // Confirmation Modal
        const confirmModal = document.getElementById('confirmModal');
        const closeConfirm = document.getElementById('closeConfirm');
        const confirmCancel = document.getElementById('confirmCancel');
        const confirmDelete = document.getElementById('confirmDelete');

        if (closeConfirm) closeConfirm.addEventListener('click', () => this.closeDeleteConfirm());
        if (confirmCancel) confirmCancel.addEventListener('click', () => this.closeDeleteConfirm());
        if (confirmDelete) confirmDelete.addEventListener('click', () => this.confirmDeleteLead());

        // Auto-close modal when clicking outside
        if (modal) {
            window.addEventListener('click', (e) => {
                if (e.target === modal) {
                    this.closeModal();
                }
            });
        }

        if (confirmModal) {
            window.addEventListener('click', (e) => {
                if (e.target === confirmModal) {
                    this.closeDeleteConfirm();
                }
            });
        }
    },

    // Open modal for adding/editing lead
    openModal(leadId = null) {
        const modal = document.getElementById('leadModal');
        const form = document.getElementById('leadForm');
        const modalTitle = document.getElementById('modalTitle');
        const deleteBtn = document.getElementById('deleteBtn');

        form.reset();
        this.editingLeadId = null;

        if (leadId) {
            const lead = this.leads.find(l => l.id === leadId);
            if (lead) {
                this.editingLeadId = leadId;
                modalTitle.textContent = 'Edit Lead';
                document.getElementById('firstName').value = lead.firstName;
                document.getElementById('lastName').value = lead.lastName;
                document.getElementById('company').value = lead.company || '';
                document.getElementById('email').value = lead.email;
                document.getElementById('phone').value = lead.phone || '';
                document.getElementById('status').value = lead.status;
                document.getElementById('value').value = lead.value || '';
                document.getElementById('notes').value = lead.notes || '';
                if (deleteBtn) deleteBtn.style.display = 'block';
            }
        } else {
            modalTitle.textContent = 'Add New Lead';
            if (deleteBtn) deleteBtn.style.display = 'none';
        }

        modal.classList.add('active');
    },

    // Close modal
    closeModal() {
        const modal = document.getElementById('leadModal');
        modal.classList.remove('active');
        this.editingLeadId = null;
    },

    // Handle form submission
    handleFormSubmit(e) {
        e.preventDefault();

        const lead = {
            id: this.editingLeadId || Date.now(),
            firstName: document.getElementById('firstName').value,
            lastName: document.getElementById('lastName').value,
            company: document.getElementById('company').value,
            email: document.getElementById('email').value,
            phone: document.getElementById('phone').value,
            status: document.getElementById('status').value,
            value: parseFloat(document.getElementById('value').value) || 0,
            notes: document.getElementById('notes').value || '',
            dateAdded: this.editingLeadId
                ? this.leads.find(l => l.id === this.editingLeadId).dateAdded
                : new Date().toISOString().split('T')[0]
        };

        if (this.editingLeadId) {
            const index = this.leads.findIndex(l => l.id === this.editingLeadId);
            if (index !== -1) {
                this.leads[index] = lead;
                this.addActivity(`Updated lead: ${lead.firstName} ${lead.lastName}`);
            }
        } else {
            this.leads.push(lead);
            this.addActivity(`Added new lead: ${lead.firstName} ${lead.lastName}`);
        }

        this.saveLeads();
        this.renderLeads();
        this.closeModal();
    },

    // Open delete confirmation
    openDeleteConfirm() {
        const confirmModal = document.getElementById('confirmModal');
        confirmModal.classList.add('active');
    },

    // Close delete confirmation
    closeDeleteConfirm() {
        const confirmModal = document.getElementById('confirmModal');
        confirmModal.classList.remove('active');
    },

    // Confirm and delete lead
    confirmDeleteLead() {
        if (this.editingLeadId) {
            const lead = this.leads.find(l => l.id === this.editingLeadId);
            this.leads = this.leads.filter(l => l.id !== this.editingLeadId);
            this.addActivity(`Deleted lead: ${lead.firstName} ${lead.lastName}`);
            this.saveLeads();
            this.renderLeads();
            this.closeDeleteConfirm();
            this.closeModal();
        }
    },

    // Apply filters to leads
    applyFilter(filter) {
        this.currentFilter = filter;
        this.currentPage = 1;

        if (filter === 'all') {
            this.filteredLeads = [...this.leads];
        } else {
            this.filteredLeads = this.leads.filter(lead => lead.status === filter);
        }

        this.renderLeads();
        this.updatePagination();
    },

    // Handle search
    handleSearch(query) {
        const searchTerm = query.toLowerCase();
        this.currentPage = 1;

        this.filteredLeads = this.leads.filter(lead => {
            const fullName = `${lead.firstName} ${lead.lastName}`.toLowerCase();
            const company = (lead.company || '').toLowerCase();
            const email = (lead.email || '').toLowerCase();
            return fullName.includes(searchTerm) || company.includes(searchTerm) || email.includes(searchTerm);
        });

        this.renderLeads();
        this.updatePagination();
    },

    // Sort leads
    sortLeads(sortBy) {
        const field = sortBy;
        this.filteredLeads.sort((a, b) => {
            let aVal = a[field];
            let bVal = b[field];

            if (field === 'name') {
                aVal = `${a.firstName} ${a.lastName}`;
                bVal = `${b.firstName} ${b.lastName}`;
            }

            if (typeof aVal === 'string') {
                return aVal.localeCompare(bVal);
            }
            return aVal - bVal;
        });

        this.renderLeads();
    },

    // Render leads table
    renderLeads() {
        const isLeadsPage = document.getElementById('leadsTableBody');
        const isDashboard = document.getElementById('recentLeadsBody');

        if (isLeadsPage) {
            this.renderLeadsTable();
        }
        if (isDashboard) {
            this.renderDashboardLeads();
        }
    },

    // Render leads table (for leads page)
    renderLeadsTable() {
        const tbody = document.getElementById('leadsTableBody');
        const start = (this.currentPage - 1) * this.itemsPerPage;
        const end = start + this.itemsPerPage;
        const paginatedLeads = this.filteredLeads.slice(start, end);

        if (paginatedLeads.length === 0) {
            tbody.innerHTML = '<tr class="empty-state"><td colspan="8">No leads found. <a href="#" id="addFirstLeadLink">Add your first lead</a></td></tr>';
            const addLink = document.getElementById('addFirstLeadLink');
            if (addLink) {
                addLink.addEventListener('click', (e) => {
                    e.preventDefault();
                    this.openModal();
                });
            }
            return;
        }

        tbody.innerHTML = paginatedLeads.map(lead => `
            <tr>
                <td>${lead.firstName} ${lead.lastName}</td>
                <td>${lead.company || '-'}</td>
                <td><span class="status-badge status-${lead.status.toLowerCase()}">${lead.status}</span></td>
                <td>${lead.email}</td>
                <td>${lead.phone || '-'}</td>
                <td>${lead.dateAdded}</td>
                <td>$${lead.value.toFixed(2)}</td>
                <td>
                    <div class="action-buttons">
                        <button class="btn btn-edit btn-small" onclick="CRM.openModal(${lead.id})">Edit</button>
                        <button class="btn btn-delete btn-small" onclick="CRM.editingLeadId = ${lead.id}; CRM.openDeleteConfirm();">Delete</button>
                    </div>
                </td>
            </tr>
        `).join('');
    },

    // Render recent leads for dashboard
    renderDashboardLeads() {
        const tbody = document.getElementById('recentLeadsBody');
        const recentLeads = this.leads.slice(-5).reverse();

        if (recentLeads.length === 0) {
            tbody.innerHTML = '<tr class="empty-state"><td colspan="6">No leads yet. <a href="leads.html">Add your first lead</a></td></tr>';
            return;
        }

        tbody.innerHTML = recentLeads.map(lead => `
            <tr>
                <td>${lead.firstName} ${lead.lastName}</td>
                <td>${lead.company || '-'}</td>
                <td><span class="status-badge status-${lead.status.toLowerCase()}">${lead.status}</span></td>
                <td>${lead.dateAdded}</td>
                <td>$${lead.value.toFixed(2)}</td>
                <td>
                    <button class="btn btn-edit btn-small" onclick="CRM.openModal(${lead.id})">Edit</button>
                </td>
            </tr>
        `).join('');
    },

    // Update dashboard metrics
    updateDashboard() {
        const totalLeads = this.leads.length;
        const thisMonth = this.getLeadsThisMonth();
        const closedLeads = this.leads.filter(l => l.status === 'Closed');
        const conversionRate = totalLeads > 0 ? ((closedLeads.length / totalLeads) * 100).toFixed(1) : 0;
        const followupsDue = this.getFollowupsDue();

        if (document.getElementById('totalLeads')) {
            document.getElementById('totalLeads').textContent = totalLeads;
        }
        if (document.getElementById('newLeads')) {
            document.getElementById('newLeads').textContent = thisMonth;
        }
        if (document.getElementById('conversionRate')) {
            document.getElementById('conversionRate').textContent = `${conversionRate}%`;
        }
        if (document.getElementById('followupsDue')) {
            document.getElementById('followupsDue').textContent = followupsDue;
        }

        this.updateActivityFeed();
    },

    // Get leads added this month
    getLeadsThisMonth() {
        const now = new Date();
        const currentMonth = now.getMonth();
        const currentYear = now.getFullYear();

        return this.leads.filter(lead => {
            const leadDate = new Date(lead.dateAdded);
            return leadDate.getMonth() === currentMonth && leadDate.getFullYear() === currentYear;
        }).length;
    },

    // Get followups due (non-closed leads)
    getFollowupsDue() {
        return this.leads.filter(l => l.status !== 'Closed').length;
    },

    // Add activity log entry
    addActivity(message) {
        const activity = {
            message,
            timestamp: new Date().toLocaleTimeString()
        };

        let activities = JSON.parse(localStorage.getItem('crm_activities') || '[]');
        activities.unshift(activity);
        activities = activities.slice(0, 20); // Keep last 20 activities
        localStorage.setItem('crm_activities', JSON.stringify(activities));
    },

    // Update activity feed
    updateActivityFeed() {
        const feed = document.getElementById('activityFeed');
        if (!feed) return;

        const activities = JSON.parse(localStorage.getItem('crm_activities') || '[]');

        if (activities.length === 0) {
            feed.innerHTML = '<p class="empty-state">No activities yet</p>';
            return;
        }

        feed.innerHTML = activities.map((activity, index) => {
            const icons = ['📝', '➕', '✏️', '🗑️', '✅'];
            const icon = icons[index % icons.length];
            return `
                <div class="activity-item">
                    <div class="activity-icon">${icon}</div>
                    <div class="activity-content">
                        <h4>${activity.message}</h4>
                        <p class="activity-time">${activity.timestamp}</p>
                    </div>
                </div>
            `;
        }).join('');
    },

    // Pagination
    updatePagination() {
        const totalPages = Math.ceil(this.filteredLeads.length / this.itemsPerPage);
        const pageInfo = document.getElementById('pageInfo');
        const prevBtn = document.getElementById('prevPage');
        const nextBtn = document.getElementById('nextPage');

        if (pageInfo) pageInfo.textContent = `Page ${this.currentPage} of ${totalPages || 1}`;
        if (prevBtn) prevBtn.disabled = this.currentPage === 1;
        if (nextBtn) nextBtn.disabled = this.currentPage === totalPages || totalPages === 0;
    },

    prevPage() {
        if (this.currentPage > 1) {
            this.currentPage--;
            this.renderLeads();
            this.updatePagination();
        }
    },

    nextPage() {
        const totalPages = Math.ceil(this.filteredLeads.length / this.itemsPerPage);
        if (this.currentPage < totalPages) {
            this.currentPage++;
            this.renderLeads();
            this.updatePagination();
        }
    }
};

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', () => {
    CRM.init();
    
    // Initialize sample data if empty
    if (CRM.leads.length === 0) {
        const sampleLeads = [
            {
                id: 1,
                firstName: 'John',
                lastName: 'Anderson',
                company: 'Tech Solutions Inc',
                email: 'john.anderson@techsolutions.com',
                phone: '(555) 123-4567',
                status: 'Qualified',
                value: 50000,
                notes: 'Interested in enterprise plan',
                dateAdded: '2024-01-15'
            },
            {
                id: 2,
                firstName: 'Sarah',
                lastName: 'Martinez',
                company: 'Digital Ventures',
                email: 'sarah@digitalventures.com',
                phone: '(555) 234-5678',
                status: 'Proposal',
                value: 75000,
                notes: 'Waiting for budget approval',
                dateAdded: '2024-01-18'
            },
            {
                id: 3,
                firstName: 'Michael',
                lastName: 'Chen',
                company: 'Cloud Systems Ltd',
                email: 'michael.chen@cloudsys.com',
                phone: '(555) 345-6789',
                status: 'New',
                value: 25000,
                notes: 'Initial contact made',
                dateAdded: '2024-02-20'
            },
            {
                id: 4,
                firstName: 'Emily',
                lastName: 'Johnson',
                company: 'Global Consulting',
                email: 'emily@globalcon.com',
                phone: '(555) 456-7890',
                status: 'Contacted',
                value: 60000,
                notes: 'Scheduled demo for next week',
                dateAdded: '2024-02-22'
            },
            {
                id: 5,
                firstName: 'David',
                lastName: 'Smith',
                company: 'Enterprise Corp',
                email: 'david@enterprisecorp.com',
                phone: '(555) 567-8901',
                status: 'Closed',
                value: 120000,
                notes: 'Contract signed and active',
                dateAdded: '2024-01-05'
            }
        ];
        
        CRM.leads = sampleLeads;
        CRM.saveLeads();
        CRM.applyFilter('all');
        
        // Add sample activities
        const sampleActivities = [
            { message: 'Added new lead: Michael Chen', timestamp: new Date().toLocaleTimeString() },
            { message: 'Updated lead: Sarah Martinez', timestamp: new Date(Date.now() - 3600000).toLocaleTimeString() },
            { message: 'Added new lead: Emily Johnson', timestamp: new Date(Date.now() - 7200000).toLocaleTimeString() },
        ];
        localStorage.setItem('crm_activities', JSON.stringify(sampleActivities));
        
        CRM.updateDashboard();
        CRM.renderLeads();
    }
});
