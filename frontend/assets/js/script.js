/* ============================================================
   AgroRent – Global JavaScript
   Handles: Navbar, Footer, Utilities, UI interactions
   ============================================================ */

'use strict';

// ── API Base URL ──────────────────────────────────────────────
// Spring Boot runs on port 8080 by default
const API_BASE = 'http://localhost:8080/api';

/* ============================================================
   API HELPER FUNCTIONS
   Centralized Fetch wrappers for all REST calls.
   Every function returns a parsed JSON object or throws an error.
   ============================================================ */

// ── GET Request ───────────────────────────────────────────────
// Usage: const data = await apiGet('/equipment?district=Coimbatore');
async function apiGet(endpoint) {
  try {
    const response = await fetch(API_BASE + endpoint, {
      method: 'GET',
      headers: { 'Content-Type': 'application/json' }
    });
    if (!response.ok) {
      const err = await response.json().catch(() => ({ message: 'Server error' }));
      throw new Error(err.message || `HTTP ${response.status}`);
    }
    return await response.json();
  } catch (err) {
    // Network error (backend not running)
    if (err.name === 'TypeError') {
      throw new Error('Cannot connect to server. Make sure Spring Boot is running on port 8080.');
    }
    throw err;
  }
}

// ── POST Request ──────────────────────────────────────────────
// Usage: const result = await apiPost('/auth/login', { loginId, password, role });
async function apiPost(endpoint, data) {
  try {
    const response = await fetch(API_BASE + endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    const json = await response.json().catch(() => ({ message: 'Server error' }));
    if (!response.ok) {
      throw new Error(json.message || `HTTP ${response.status}`);
    }
    return json;
  } catch (err) {
    if (err.name === 'TypeError') {
      throw new Error('Cannot connect to server. Make sure Spring Boot is running on port 8080.');
    }
    throw err;
  }
}

// ── Resolve Image Path ─────────────────────────────────────────
// Handles Unsplash links, uploaded files, and local seeded assets
function resolveImagePath(path) {
  if (!path) return 'https://images.unsplash.com/photo-1530267981375-f0de937f5f13?w=600';
  if (path.startsWith('http://') || path.startsWith('https://') || path.startsWith('data:')) {
    return path;
  }
  // Local seeded images in assets/images/
  if (path.startsWith('assets/images/')) {
    return path;
  }
  // Backend uploaded images stored in uploads/images/ and served at /images/
  if (path.startsWith('/images/')) {
    return 'http://localhost:8080' + path;
  }
  if (path.startsWith('images/')) {
    return 'http://localhost:8080/' + path;
  }
  return path;
}


// ── PUT Request ───────────────────────────────────────────────
// Usage: const result = await apiPut('/bookings/id123', { status: 'Confirmed' });
async function apiPut(endpoint, data) {
  try {
    const response = await fetch(API_BASE + endpoint, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    const json = await response.json().catch(() => ({ message: 'Server error' }));
    if (!response.ok) {
      throw new Error(json.message || `HTTP ${response.status}`);
    }
    return json;
  } catch (err) {
    if (err.name === 'TypeError') {
      throw new Error('Cannot connect to server. Make sure Spring Boot is running on port 8080.');
    }
    throw err;
  }
}

// ── DELETE Request ────────────────────────────────────────────
// Usage: const result = await apiDelete('/users/id123');
async function apiDelete(endpoint) {
  try {
    const response = await fetch(API_BASE + endpoint, {
      method: 'DELETE',
      headers: { 'Content-Type': 'application/json' }
    });
    const json = await response.json().catch(() => ({ message: 'Server error' }));
    if (!response.ok) {
      throw new Error(json.message || `HTTP ${response.status}`);
    }
    return json;
  } catch (err) {
    if (err.name === 'TypeError') {
      throw new Error('Cannot connect to server. Make sure Spring Boot is running on port 8080.');
    }
    throw err;
  }
}

// ── Set button loading state ──────────────────────────────────
// Shows spinner on button while API call is in progress
function setButtonLoading(btnId, textId, loaderId, loading) {
  const btn    = document.getElementById(btnId);
  const text   = document.getElementById(textId);
  const loader = document.getElementById(loaderId);
  if (!btn) return;
  btn.disabled               = loading;
  if (text)   text.style.display   = loading ? 'none'         : 'inline-flex';
  if (loader) loader.style.display = loading ? 'inline-flex'  : 'none';
}

// ── Session Keys (sessionStorage) ──────────────────────────────
const SESSION_USER_KEY = 'agrorent_user';

/* ============================================================
   SESSION MANAGEMENT
   Simple session using sessionStorage (no JWT)
   ============================================================ */

// Save logged-in user data to sessionStorage
function saveSession(user) {
  sessionStorage.setItem(SESSION_USER_KEY, JSON.stringify(user));
}

// Retrieve logged-in user from sessionStorage
function getSession() {
  const data = sessionStorage.getItem(SESSION_USER_KEY);
  return data ? JSON.parse(data) : null;
}

// Clear session (logout)
function clearSession() {
  sessionStorage.removeItem(SESSION_USER_KEY);
}

// Check if a user is logged in
function isLoggedIn() {
  return getSession() !== null;
}

// Get logged-in user's role
function getUserRole() {
  const user = getSession();
  return user ? user.role : null;
}

/* ============================================================
   NAVBAR HTML (injected into every page)
   ============================================================ */
function getNavbarHTML() {
  const user = getSession();

  // Build the right-side nav items based on login state
  let rightNav = '';

  if (user) {
    // Logged-in user navbar
    rightNav = `
      <li class="nav-item">
        <a class="nav-link" href="equipment.html">
          <i class="bi bi-tractor me-1"></i>Browse
        </a>
      </li>
      <li class="nav-item">
        <a class="nav-link" href="dashboard.html">
          <i class="bi bi-speedometer2 me-1"></i>Dashboard
        </a>
      </li>
      ${user.role === 'Admin' ? `
      <li class="nav-item">
        <a class="nav-link" href="admin.html">
          <i class="bi bi-shield-check me-1"></i>Admin
        </a>
      </li>` : ''}
      <li class="nav-item dropdown">
        <a class="nav-link dropdown-toggle d-flex align-items-center gap-2"
           href="#" role="button" data-bs-toggle="dropdown">
          <span style="width:32px;height:32px;background:rgba(244,162,97,0.2);
                       border-radius:50%;display:inline-flex;align-items:center;
                       justify-content:center;font-size:1rem;color:var(--gold);">
            <i class="bi bi-person-fill"></i>
          </span>
          ${user.fullName ? user.fullName.split(' ')[0] : 'Account'}
        </a>
        <ul class="dropdown-menu dropdown-menu-end" style="border-radius:12px;border:1px solid rgba(45,106,79,0.1);box-shadow:0 8px 30px rgba(0,0,0,0.12);padding:0.5rem;">
          <li><span class="dropdown-item-text text-muted" style="font-size:0.8rem;padding:0.5rem 1rem;">${user.role}</span></li>
          <li><hr class="dropdown-divider my-1"></li>
          <li><a class="dropdown-item" href="dashboard.html"><i class="bi bi-speedometer2 me-2"></i>Dashboard</a></li>
          <li><a class="dropdown-item" href="booking.html"><i class="bi bi-calendar-check me-2"></i>My Bookings</a></li>
          <li><hr class="dropdown-divider my-1"></li>
          <li><a class="dropdown-item text-danger" href="#" onclick="logout()"><i class="bi bi-box-arrow-right me-2"></i>Logout</a></li>
        </ul>
      </li>
    `;
  } else {
    // Guest navbar
    rightNav = `
      <li class="nav-item">
        <a class="nav-link" href="equipment.html">
          <i class="bi bi-tractor me-1"></i>Browse Equipment
        </a>
      </li>
      <li class="nav-item ms-2">
        <a class="nav-link btn-nav-login" href="login.html">Login</a>
      </li>
      <li class="nav-item ms-2">
        <a class="nav-link btn-nav-register" href="register.html">Register Free</a>
      </li>
    `;
  }

  return `
    <nav class="navbar navbar-expand-lg fixed-top" id="mainNavbar">
      <div class="container">
        <!-- Brand Logo -->
        <a class="navbar-brand" href="index.html">
          <div class="brand-logo-circle">🌾</div>
          <span class="brand-text">Agro<span>Rent</span></span>
        </a>

        <!-- Mobile Toggle -->
        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse" data-bs-target="#navbarMain">
          <span class="navbar-toggler-icon"></span>
        </button>

        <!-- Nav Links -->
        <div class="collapse navbar-collapse" id="navbarMain">
          <ul class="navbar-nav me-auto">
            <li class="nav-item">
              <a class="nav-link" href="index.html">Home</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="equipment.html">Equipment</a>
            </li>
            <li class="nav-item">
              <a class="nav-link" href="index.html#how-it-works">How It Works</a>
            </li>
          </ul>
          <ul class="navbar-nav ms-auto align-items-center gap-1">
            ${rightNav}
          </ul>
        </div>
      </div>
    </nav>
  `;
}

/* ============================================================
   FOOTER HTML (injected into every page)
   ============================================================ */
function getFooterHTML() {
  return `
    <footer>
      <div class="container">
        <div class="row g-4">
          <!-- Brand Column -->
          <div class="col-lg-4 col-md-6">
            <div class="footer-brand">🌾 Agro<span>Rent</span></div>
            <p class="footer-tagline">Smart Farm Equipment Rental & Sharing Platform</p>
            <p class="mt-3" style="color:rgba(255,255,255,0.6);font-size:0.9rem;line-height:1.7;">
              Connecting farmers with equipment owners across Tamil Nadu.
              Making modern agriculture accessible and affordable for every farmer.
            </p>
            <div class="footer-social mt-3">
              <a href="#" title="Facebook"><i class="bi bi-facebook"></i></a>
              <a href="#" title="Twitter"><i class="bi bi-twitter-x"></i></a>
              <a href="#" title="Instagram"><i class="bi bi-instagram"></i></a>
              <a href="#" title="YouTube"><i class="bi bi-youtube"></i></a>
            </div>
          </div>

          <!-- Quick Links -->
          <div class="col-lg-2 col-md-3 col-6">
            <h6 class="footer-heading">Quick Links</h6>
            <ul class="footer-links">
              <li><a href="index.html">Home</a></li>
              <li><a href="equipment.html">Browse Equipment</a></li>
              <li><a href="register.html">Register</a></li>
              <li><a href="login.html">Login</a></li>
              <li><a href="booking.html">My Bookings</a></li>
            </ul>
          </div>

          <!-- Equipment Categories -->
          <div class="col-lg-2 col-md-3 col-6">
            <h6 class="footer-heading">Equipment</h6>
            <ul class="footer-links">
              <li><a href="equipment.html?category=Tractor">Tractors</a></li>
              <li><a href="equipment.html?category=Harvester">Harvesters</a></li>
              <li><a href="equipment.html?category=Sprayer">Sprayers</a></li>
              <li><a href="equipment.html?category=Rotavator">Rotavators</a></li>
              <li><a href="equipment.html?category=Power Tiller">Power Tillers</a></li>
            </ul>
          </div>

          <!-- Districts -->
          <div class="col-lg-2 col-md-6">
            <h6 class="footer-heading">Districts</h6>
            <ul class="footer-links">
              <li><a href="equipment.html?district=Coimbatore">Coimbatore</a></li>
              <li><a href="equipment.html?district=Madurai">Madurai</a></li>
              <li><a href="equipment.html?district=Thanjavur">Thanjavur</a></li>
              <li><a href="equipment.html?district=Salem">Salem</a></li>
              <li><a href="equipment.html?district=Erode">Erode</a></li>
            </ul>
          </div>

          <!-- Contact -->
          <div class="col-lg-2 col-md-6">
            <h6 class="footer-heading">Contact</h6>
            <ul class="footer-links">
              <li><a href="#"><i class="bi bi-envelope me-1"></i>support@agrorent.com</a></li>
              <li><a href="#"><i class="bi bi-telephone me-1"></i>1800-123-4567</a></li>
              <li><a href="#"><i class="bi bi-geo-alt me-1"></i>Chennai, Tamil Nadu</a></li>
            </ul>
          </div>
        </div>

        <hr class="footer-divider">

        <div class="row align-items-center">
          <div class="col-md-6">
            <p style="color:rgba(255,255,255,0.5);font-size:0.85rem;margin:0;">
              &copy; 2025 AgroRent. All rights reserved. Final Year Engineering Project.
            </p>
          </div>
          <div class="col-md-6 text-md-end">
            <p style="color:rgba(255,255,255,0.5);font-size:0.85rem;margin:0;">
              Built with ❤️ using Spring Boot + MongoDB
            </p>
          </div>
        </div>
      </div>
    </footer>
  `;
}

/* ============================================================
   INJECT NAVBAR & FOOTER
   Called on every page's DOMContentLoaded
   ============================================================ */
function injectNavAndFooter() {
  const navEl = document.getElementById('navbar-placeholder');
  const footEl = document.getElementById('footer-placeholder');

  if (navEl)  navEl.innerHTML  = getNavbarHTML();
  if (footEl) footEl.innerHTML = getFooterHTML();

  // Highlight the active nav link based on current page
  setActiveNavLink();
}

// Mark the current page's nav link as active
function setActiveNavLink() {
  const currentPage = window.location.pathname.split('/').pop() || 'index.html';
  const links = document.querySelectorAll('#mainNavbar .nav-link');
  links.forEach(link => {
    const href = link.getAttribute('href') || '';
    if (href === currentPage || href.endsWith(currentPage)) {
      link.classList.add('active');
    }
  });
}

/* ============================================================
   LOGOUT
   ============================================================ */
function logout() {
  clearSession();
  showToast('Logged out successfully. See you again! 👋', 'info');
  setTimeout(() => { window.location.href = 'index.html'; }, 1200);
}

/* ============================================================
   TOAST NOTIFICATIONS
   Usage: showToast('message', 'success' | 'error' | 'info' | 'warning')
   ============================================================ */
function showToast(message, type = 'success') {
  // Create container if it doesn't exist
  let container = document.querySelector('.toast-container-custom');
  if (!container) {
    container = document.createElement('div');
    container.className = 'toast-container-custom';
    document.body.appendChild(container);
  }

  // Icon map
  const icons = {
    success: 'bi-check-circle-fill',
    error:   'bi-x-circle-fill',
    info:    'bi-info-circle-fill',
    warning: 'bi-exclamation-triangle-fill'
  };

  // Create toast element
  const toast = document.createElement('div');
  toast.className = `toast-custom ${type}`;
  toast.innerHTML = `
    <i class="bi ${icons[type] || icons.info} toast-custom-icon"></i>
    <span class="toast-custom-msg">${message}</span>
    <i class="bi bi-x toast-custom-close" onclick="this.parentElement.remove()"></i>
  `;

  container.appendChild(toast);

  // Auto-remove after 4 seconds
  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateX(120%)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

/* ============================================================
   FORM VALIDATION HELPERS
   ============================================================ */

// Show error under a form field
function showFieldError(inputEl, message) {
  clearFieldError(inputEl);
  inputEl.classList.add('is-invalid');
  const error = document.createElement('div');
  error.className = 'invalid-feedback';
  error.textContent = message;
  inputEl.parentNode.appendChild(error);
}

// Clear error from a form field
function clearFieldError(inputEl) {
  inputEl.classList.remove('is-invalid');
  inputEl.classList.remove('is-valid');
  const existing = inputEl.parentNode.querySelector('.invalid-feedback');
  if (existing) existing.remove();
}

// Mark a field as valid
function markFieldValid(inputEl) {
  clearFieldError(inputEl);
  inputEl.classList.add('is-valid');
}

// Validate email format
function isValidEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

// Validate phone (10-digit Indian mobile)
function isValidPhone(phone) {
  return /^[6-9]\d{9}$/.test(phone);
}

/* ============================================================
   ROLE SELECTOR (Register page)
   ============================================================ */
function initRoleSelector() {
  const roleOptions = document.querySelectorAll('.role-option');
  roleOptions.forEach(option => {
    option.addEventListener('click', () => {
      // Remove selected from all
      roleOptions.forEach(o => o.classList.remove('selected'));
      // Add selected to clicked
      option.classList.add('selected');
      // Check the radio input inside
      const radio = option.querySelector('input[type="radio"]');
      if (radio) radio.checked = true;
    });
  });
}

/* ============================================================
   COUNTER ANIMATION (Stats section)
   ============================================================ */
function animateCounters() {
  const counters = document.querySelectorAll('.counter-value');
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const target = parseInt(entry.target.dataset.target || entry.target.textContent);
        const duration = 1500;
        const start = Date.now();
        const initial = 0;

        const timer = setInterval(() => {
          const elapsed = Date.now() - start;
          const progress = Math.min(elapsed / duration, 1);
          // Ease-out
          const eased = 1 - Math.pow(1 - progress, 3);
          entry.target.textContent = Math.floor(initial + (target - initial) * eased).toLocaleString('en-IN');
          if (progress >= 1) clearInterval(timer);
        }, 16);

        observer.unobserve(entry.target);
      }
    });
  }, { threshold: 0.3 });

  counters.forEach(counter => observer.observe(counter));
}

/* ============================================================
   EQUIPMENT CARD BUILDER
   Creates HTML for an equipment card given an equipment object.
   ============================================================ */
function buildEquipmentCard(eq) {
  const stars = buildStars(eq.rating || 0);
  const available = eq.availability !== false;
  const imgSrc = resolveImagePath(eq.imagePath);

  return `
    <div class="col-lg-4 col-md-6 mb-4 animate-fade-up">
      <div class="equipment-card">
        <div class="equipment-card-img">
          <img src="${imgSrc}"
               alt="${eq.equipmentName}"
               onerror="this.src='https://images.unsplash.com/photo-1625246333195-78d9c38ad449?w=600'">
          <div class="equipment-card-overlay"></div>
          <span class="availability-badge ${available ? 'available' : 'unavailable'}">
            ${available ? '✓ Available' : '✗ Booked'}
          </span>
          <span class="category-badge">${eq.category || 'Equipment'}</span>
        </div>
        <div class="equipment-card-body">
          <div class="equipment-name">${eq.equipmentName}</div>
          <div class="equipment-owner" style="font-size:0.8rem;margin-bottom:0.4rem;color:var(--text-muted);">
            Owner: <a href="#" style="color:var(--primary);font-weight:600;text-decoration:underline;" onclick="event.preventDefault(); event.stopPropagation(); showOwnerEquipments('${eq.ownerId}', '${eq.ownerName || 'Equipment Owner'}')">${eq.ownerName || 'Equipment Owner'}</a>
          </div>
          <div class="equipment-location">
            <i class="bi bi-geo-alt-fill text-green"></i>
            ${eq.village ? eq.village + ', ' : ''}${eq.district || ''}
          </div>
          <div class="equipment-rating">
            <div class="stars">${stars}</div>
            <span class="rating-value">${(eq.rating || 0).toFixed(1)}</span>
          </div>
          <div class="equipment-price mt-auto">
            <span class="price-amount">₹${(eq.pricePerHour || Math.round((eq.pricePerDay || 0) / 8) || 200).toLocaleString('en-IN')}</span>
            <span class="price-unit">/hour</span>
          </div>
        </div>
        <div class="equipment-card-footer">
          <a href="equipment-details.html?id=${eq.id}" class="btn btn-primary-green btn-sm flex-fill"
             style="justify-content:center;border-radius:8px;padding:0.5rem;">
            <i class="bi bi-eye"></i> View Details
          </a>
          ${available ? `
          <a href="equipment-details.html?id=${eq.id}#booking" class="btn btn-gold btn-sm flex-fill"
             style="justify-content:center;border-radius:8px;padding:0.5rem;">
            <i class="bi bi-calendar-check"></i> Book
          </a>` : `
          <button class="btn btn-sm flex-fill" disabled
                  style="background:#f1f5f9;color:#94a3b8;border-radius:8px;padding:0.5rem;">
            Not Available
          </button>`}
        </div>
      </div>
    </div>
  `;
}

// Build star HTML from a rating value (0–5)
function buildStars(rating) {
  const full  = Math.floor(rating);
  const half  = rating % 1 >= 0.5 ? 1 : 0;
  const empty = 5 - full - half;

  return '★'.repeat(full) +
         (half ? '½' : '') +
         '☆'.repeat(empty);
}

/* ============================================================
   BOOKING CARD BUILDER
   ============================================================ */
function buildBookingCard(booking) {
  const statusClass   = 'status-' + (booking.status || 'pending').toLowerCase().replace(/ /g, '-');
  const paymentClass  = 'payment-' + (booking.paymentStatus || 'pending').toLowerCase();

  const fromDate = booking.bookingDate ? new Date(booking.bookingDate).toLocaleDateString('en-IN', {day:'2-digit',month:'short',year:'numeric'}) : 'N/A';
  const toDate   = booking.returnDate  ? new Date(booking.returnDate).toLocaleDateString('en-IN',  {day:'2-digit',month:'short',year:'numeric'}) : 'N/A';

  return `
    <div class="booking-card">
      <div class="booking-card-header">
        <div>
          <strong>${booking.equipmentName || 'Equipment'}</strong>
          <div style="font-size:0.8rem;color:var(--text-muted);">
            Booking ID: #${(booking.id || '').slice(-8).toUpperCase()}
          </div>
        </div>
        <div class="d-flex gap-2 align-items-center">
          <span class="booking-status-badge ${statusClass}">${booking.status || 'Pending'}</span>
          <span class="payment-badge ${paymentClass}">${booking.paymentStatus || 'Pending'}</span>
        </div>
      </div>
      <div class="booking-card-body">
        <div class="row g-3">
          <div class="col-sm-4">
            <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px;">From</div>
            <div style="font-weight:700;">${fromDate}</div>
          </div>
          <div class="col-sm-4">
            <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px;">To</div>
            <div style="font-weight:700;">${toDate}</div>
          </div>
          <div class="col-sm-4">
            <div style="font-size:0.75rem;color:var(--text-muted);text-transform:uppercase;letter-spacing:1px;">Total Amount</div>
            <div style="font-weight:800;color:var(--primary);font-size:1.1rem;">₹${(booking.totalAmount || 0).toLocaleString('en-IN')}</div>
          </div>
        </div>
        ${booking.farmerName ? `<div class="mt-2" style="font-size:0.85rem;color:var(--text-muted);">
          <i class="bi bi-person me-1"></i>${booking.farmerName}
          ${booking.farmerPhone ? `· <i class="bi bi-telephone me-1"></i>${booking.farmerPhone}` : ''}
        </div>` : ''}
      </div>
    </div>
  `;
}

/* ============================================================
   URL QUERY PARAMETER HELPER
   ============================================================ */
function getQueryParam(name) {
  const params = new URLSearchParams(window.location.search);
  return params.get(name);
}

/* ============================================================
   FORMAT CURRENCY (Indian Rupees)
   ============================================================ */
function formatINR(amount) {
  return '₹' + (amount || 0).toLocaleString('en-IN');
}

/* ============================================================
   FORMAT DATE
   ============================================================ */
function formatDate(dateStr) {
  if (!dateStr) return 'N/A';
  return new Date(dateStr).toLocaleDateString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric'
  });
}

/* ============================================================
   REDIRECT IF NOT LOGGED IN
   Call this on protected pages
   ============================================================ */
function requireLogin(redirectTo = 'login.html') {
  if (!isLoggedIn()) {
    showToast('Please login to continue.', 'warning');
    setTimeout(() => { window.location.href = redirectTo; }, 1000);
    return false;
  }
  return true;
}

/* ============================================================
   REQUIRE ROLE
   Call with required role string on role-protected pages
   ============================================================ */
function requireRole(role, redirectTo = 'dashboard.html') {
  const user = getSession();
  if (!user || user.role !== role) {
    showToast('Access denied. Insufficient permissions.', 'error');
    setTimeout(() => { window.location.href = redirectTo; }, 1000);
    return false;
  }
  return true;
}

/* ============================================================
   SCROLL ANIMATIONS (Intersection Observer)
   ============================================================ */
function initScrollAnimations() {
  const animatedEls = document.querySelectorAll('.animate-fade-up');
  const observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.style.opacity   = '1';
        entry.target.style.transform = 'translateY(0)';
      }
    });
  }, { threshold: 0.1 });

  animatedEls.forEach(el => {
    el.style.opacity   = '0';
    el.style.transform = 'translateY(24px)';
    el.style.transition = 'all 0.6s ease';
    observer.observe(el);
  });
}

/* ============================================================
   CALCULATE RENTAL DAYS & AMOUNT
   ============================================================ */
function calculateRentalAmount(bookingDate, returnDate, pricePerDay) {
  if (!bookingDate || !returnDate || !pricePerDay) return { days: 0, total: 0 };
  const from  = new Date(bookingDate);
  const to    = new Date(returnDate);
  const days  = Math.max(0, Math.ceil((to - from) / (1000 * 60 * 60 * 24)));
  const total = days * pricePerDay;
  return { days, total };
}

/* ============================================================
   DISTRICT LIST (Tamil Nadu)
   ============================================================ */
const TN_DISTRICTS = [
  "Ariyalur", "Chengalpattu", "Chennai", "Coimbatore", "Cuddalore",
  "Dharmapuri", "Dindigul", "Erode", "Kallakurichi", "Kanchipuram",
  "Kanyakumari", "Karur", "Krishnagiri", "Madurai", "Mayiladuthurai",
  "Nagapattinam", "Namakkal", "Nilgiris", "Perambalur", "Pudukkottai",
  "Ramanathapuram", "Ranipet", "Salem", "Sivagangai", "Tenkasi",
  "Thanjavur", "Theni", "Thoothukudi", "Tiruchirappalli", "Tirunelveli",
  "Tirupathur", "Tiruppur", "Tiruvallur", "Tiruvannamalai", "Tiruvarur",
  "Vellore", "Villupuram", "Virudhunagar"
];

// Build a <select> dropdown for Tamil Nadu districts
function buildDistrictOptions(selectedDistrict = '') {
  return TN_DISTRICTS.map(d =>
    `<option value="${d}" ${d === selectedDistrict ? 'selected' : ''}>${d}</option>`
  ).join('');
}

/* ============================================================
   EQUIPMENT CATEGORIES
   ============================================================ */
const EQUIPMENT_CATEGORIES = [
  "Tractor", "Harvester", "Sprayer", "Rotavator", "Power Tiller",
  "Plough", "Seeder", "Transplanter", "Weeder", "Water Pump", "Land Leveller"
];

// Build category options
function buildCategoryOptions(selected = '') {
  return EQUIPMENT_CATEGORIES.map(c =>
    `<option value="${c}" ${c === selected ? 'selected' : ''}>${c}</option>`
  ).join('');
}

/* ============================================================
   INITIALIZE PAGE
   Called at the end of every page's script block
   ============================================================ */
document.addEventListener('DOMContentLoaded', () => {
  // 1. Inject navbar and footer
  injectNavAndFooter();

  // 2. Start scroll animations
  initScrollAnimations();

  // 3. Start counter animations
  animateCounters();

  // 4. Initialize role selector if on register page
  initRoleSelector();

  // 5. Navbar scroll effect (add shadow on scroll)
  window.addEventListener('scroll', () => {
    const navbar = document.querySelector('#mainNavbar');
    if (!navbar) return;
    if (window.scrollY > 50) {
      navbar.style.boxShadow = '0 4px 30px rgba(0,0,0,0.2)';
    } else {
      navbar.style.boxShadow = '0 2px 20px rgba(0,0,0,0.15)';
    }
  });
});

/* ============================================================
   SHOW OTHER OWNER EQUIPMENTS IN A MODAL
   ============================================================ */
async function showOwnerEquipments(ownerId, ownerName) {
  try {
    showToast('Fetching ' + ownerName + '\'s equipment listings...', 'info');
    const all = await apiGet('/equipment/owner/' + ownerId);

    let listHtml = '';
    if (!all || all.length === 0) {
      listHtml = `<div class="text-center py-4 text-muted">No other equipment listed by this owner.</div>`;
    } else {
      listHtml = all.map(eq => {
        const imgSrc = resolveImagePath(eq.imagePath);
        return `
          <div class="d-flex align-items-center gap-3 mb-3 p-2" style="border:1px solid rgba(45,106,79,0.1);border-radius:8px;background:#fcfdfc;">
            <img src="${imgSrc}" 
                 style="width:70px;height:60px;object-fit:cover;border-radius:6px;"
                 onerror="this.src='https://images.unsplash.com/photo-1625246333195-78d9c38ad449?w=150'" />
            <div class="flex-grow-1">
              <div style="font-weight:700;font-size:0.9rem;color:var(--primary);">${eq.equipmentName}</div>
              <div style="font-size:0.75rem;color:var(--text-muted);">${eq.category || 'Equipment'} · ${eq.village || ''}, ${eq.district || ''}</div>
              <div style="font-weight:600;font-size:0.8rem;color:var(--gold);">₹${(eq.pricePerDay || 0).toLocaleString('en-IN')}/day</div>
            </div>
            <div>
              <a href="equipment-details.html?id=${eq.id}" class="btn btn-sm btn-primary-green" style="font-size:0.75rem;padding:0.25rem 0.5rem;">View</a>
            </div>
          </div>
        `;
      }).join('');
    }

    let modalEl = document.getElementById('ownerEquipmentsModal');
    if (!modalEl) {
      modalEl = document.createElement('div');
      modalEl.id = 'ownerEquipmentsModal';
      modalEl.className = 'modal fade';
      modalEl.setAttribute('tabindex', '-1');
      modalEl.innerHTML = `
        <div class="modal-dialog modal-dialog-centered modal-md">
          <div class="modal-content" style="border-radius:15px;overflow:hidden;border:none;box-shadow:var(--shadow-lg);">
            <div class="modal-header" style="background:var(--gradient-primary);color:#fff;border:none;">
              <h5 class="modal-title" id="ownerModalTitle" style="font-family:'Outfit',sans-serif;font-weight:700;">Owner Listings</h5>
              <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body" id="ownerModalBody" style="max-height:400px;overflow-y:auto;padding:1.5rem;">
              <!-- Listings will go here -->
            </div>
          </div>
        </div>
      `;
      document.body.appendChild(modalEl);
    }

    document.getElementById('ownerModalTitle').textContent = `${ownerName}'s Listings`;
    document.getElementById('ownerModalBody').innerHTML = listHtml;

    // Show modal using bootstrap
    const modal = new bootstrap.Modal(modalEl);
    modal.show();

  } catch (err) {
    showToast(err.message || 'Failed to retrieve owner listings.', 'error');
  }
}
