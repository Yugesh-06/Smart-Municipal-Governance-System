// --- Configuration ---
const BASE_API_URL = 'http://localhost:8081/api';
const AUTH_STATUS_API = `${BASE_API_URL}/status`; 
// *** CORRECTED: Using the public endpoint created in the backend ***
const PUBLIC_NEWS_API_URL = `${BASE_API_URL}/v1/public/news/1`; // Assuming public news for Municipality ID 1
const NEWS_TICKER_API_URL = `${BASE_API_URL}/public/news-headlines`; // Re-using old variable for clarity
const BUDGET_API_URL = `${BASE_API_URL}/budget`; 
const PROJECTS_API_URL = `${BASE_API_URL}/projects`; // API URL for Projects

// --- Global State ---
// This variable holds the municipality name for the logged-in user.
let USER_MUNICIPALITY = "Central Zone (Default)"; 


// -----------------------------------------------------------------------------------
// --- 1. CORE UTILITY FUNCTIONS (Authentication & Navigation) ---

/**
 * Hides all dashboard content sections and shows the specified one.
 * Also manages the 'active' state of navigation links.
 * @param {string} sectionName - The name of the section to show (e.g., 'home', 'budget').
 */
function showSection(sectionName) {
    // Map short name from data-section to actual element ID
    const sectionMap = {
        'home': 'dashboard-home-section',
        'budget': 'budget-section',
        'projects': 'projects-section', 
        'complaints': 'complaints-section'
    };
    
    const targetSectionId = sectionMap[sectionName];
    if (!targetSectionId) return; 

    // Hide all content sections inside the user-dashboard
    const sections = document.querySelectorAll('#user-dashboard .dashboard-content-section');
    sections.forEach(section => {
        section.style.display = 'none';
    });

    // Show the target section
    const targetSection = document.getElementById(targetSectionId);
    if (targetSection) {
        targetSection.style.display = 'block';
        
        // Special case: Load data when section is activated
        if (sectionName === 'budget') {
            loadStateBudget();
            // Automatically load the budget for the user's municipality
            loadLocalBudgetFromUI(); 
        } 
        else if (sectionName === 'projects') {
             loadProjects(); 
        }
    }
    
    // Manage active state of dashboard navigation links (index.html only)
    document.querySelectorAll('nav a').forEach(link => {
        link.classList.remove('active');
        if (link.getAttribute('data-section') === sectionName) {
            link.classList.add('active');
        }
    });
}

function toggleAuthNavigation(isLoggedIn) {
    const authLinks = document.querySelectorAll('.auth-nav-link');
    authLinks.forEach(link => {
        link.classList.toggle('hidden', !isLoggedIn);
    });

    const currentPath = window.location.pathname;
    document.querySelectorAll('nav a').forEach(link => {
        if (currentPath.includes('about.html')) {
            if (link.getAttribute('href') === 'about.html') {
                 link.classList.add('active');
            } else if (link.hasAttribute('data-section')) {
                 link.classList.remove('active'); 
            }
        }
    });
}


function handleLoginSuccess(userData) {
    const userName = userData.name || 'Citizen';
    // Retrieve municipality name, defaulting if not found
    const municipalityName = userData.municipality || localStorage.getItem('userMunicipality') || "Central Zone";

    // Store login state
    localStorage.setItem('userName', userName); 
    localStorage.setItem('userMunicipality', municipalityName); 
    
    // Set the global variable
    USER_MUNICIPALITY = municipalityName; 
    
    const loginBtn = document.getElementById('login-btn');
    const userProfile = document.getElementById('user-profile');
    const welcomeMsg = document.getElementById('welcome-msg');
    const publicHero = document.getElementById('public-hero');
    const userDashboard = document.getElementById('user-dashboard');
    const authModal = document.getElementById('auth-modal');
    
    // UI VISIBILITY
    if (loginBtn) loginBtn.style.display = 'none';
    if (userProfile) userProfile.style.display = 'flex';
    if (authModal) authModal.style.display = 'none';
    
    // Check if we are on the index.html to toggle dashboard/hero
    if (publicHero && userDashboard) {
        publicHero.style.display = 'none';
        userDashboard.style.display = 'block';
    }
    
    // GREETING MESSAGE
    if (welcomeMsg) welcomeMsg.textContent = `Welcome, ${userName}!`; 

    // Set municipality name on the Home Dashboard
    const homeMunicipalityElement = document.getElementById('home-municipality-name');
    if (homeMunicipalityElement) {
        homeMunicipalityElement.textContent = municipalityName;
    }

    // SHOW AUTHENTICATED LINKS
    toggleAuthNavigation(true); 
    
    // Only show the dashboard home section if we are on index.html
    if (window.location.pathname.includes('index.html') || window.location.pathname === '/') {
        showSection('home');
    }
}

function handleLogout() {
    // Clear local storage on logout
    localStorage.removeItem('userName'); 
    localStorage.removeItem('userMunicipality'); 

    const loginBtn = document.getElementById('login-btn');
    const userProfile = document.getElementById('user-profile');
    const publicHero = document.getElementById('public-hero');
    const userDashboard = document.getElementById('user-dashboard');

    // UI VISIBILITY
    if (loginBtn) loginBtn.style.display = 'block';
    if (userProfile) userProfile.style.display = 'none';

    // Check if we are on the index.html to toggle dashboard/hero
    if (publicHero && userDashboard) {
        publicHero.style.display = 'block';
        userDashboard.style.display = 'none';
    }

    // HIDE AUTHENTICATED LINKS
    toggleAuthNavigation(false); 
    
    // Hide all dashboard sections when logging out
    document.querySelectorAll('#user-dashboard .dashboard-content-section').forEach(section => {
        section.style.display = 'none';
    });
}

async function checkServerLoginStatus() {
    const storedUserName = localStorage.getItem('userName');
    const storedMunicipality = localStorage.getItem('userMunicipality'); 
    
    if (storedUserName) {
        handleLoginSuccess({ name: storedUserName, municipality: storedMunicipality }); 
        return; 
    }
    
    try {
        const response = await fetch(AUTH_STATUS_API, { method: 'GET', cache: 'no-cache' }); 
        const data = await response.json();

        if (data.isLoggedIn) {
            handleLoginSuccess({ name: data.fullName, municipality: data.municipalityName || "Central Zone" }); 
        } else {
            handleLogout();
        }
    } catch (error) {
        console.warn("Could not reach auth status API. Assuming logged out.");
        handleLogout();
    }
}


// -----------------------------------------------------------------------------------
// --- 2. NEWS TICKER FUNCTIONS ---

async function fetchNewsForTicker() {
    const tickerElement = document.getElementById('news-ticker');
    if (!tickerElement) return;

    try {
        const response = await fetch(NEWS_TICKER_API_URL, { method: 'GET', cache: 'no-cache' });
        if (!response.ok) {
            throw new Error(`HTTP Status: ${response.status}`);
        }
        const headlines = await response.json();
        
        if (headlines && headlines.length > 0) {
            const combinedNews = "🔥 LATEST UPDATES | " + headlines.join(' | ') + " | ";
            tickerElement.textContent = combinedNews.repeat(5); 
        } else {
            tickerElement.textContent = "🔥 LATEST UPDATES | No recent announcements available | ";
        }
    } catch (error) {
        console.error("Error fetching news for ticker:", error);
        tickerElement.textContent = "⚠️ ERROR: Could not connect to API for news ticker (Port 8081) | ";
    }
}

// -----------------------------------------------------------------------------------
// --- 3. PUBLIC NEWS LOADING FUNCTIONS (New Implementation) ---

/**
 * Fetches the latest public news and displays it on the public hero section.
 */
async function loadPublicNews() {
    // This is the container in index.html where the news cards will go.
    const container = document.querySelector('#public-hero .trending-news-grid');
    if (!container) return;

    container.innerHTML = '<p style="text-align: center;">Loading latest municipal announcements...</p>';

    try {
        const response = await fetch(PUBLIC_NEWS_API_URL, { method: 'GET', cache: 'no-cache' });

        if (response.status === 404) {
             container.innerHTML = '<p style="text-align: center; color: #6c757d;">No recent news found for this municipality.</p>';
             return;
        }

        if (!response.ok) {
            throw new Error(`HTTP Status: ${response.status}`);
        }

        const newsItems = await response.json();
        container.innerHTML = ''; // Clear loading message

        if (newsItems.length === 0) {
            container.innerHTML = '<p style="text-align: center; color: #6c757d;">No recent news found for this municipality.</p>';
            return;
        }

        newsItems.forEach(item => {
            const card = document.createElement('div');
            card.className = 'news-card'; // Use your existing news-card style
            
            // Format the date nicely
            const publishDate = new Date(item.createdAt).toLocaleDateString('en-IN', {
                year: 'numeric', month: 'short', day: 'numeric'
            });
            
            // Truncate content for the card view
            const shortContent = item.content.substring(0, 150) + (item.content.length > 150 ? '...' : '');

            card.innerHTML = `
                <div class="news-header">
                    <h4><i class="fas fa-bullhorn"></i> ${item.title}</h4>
                    <span class="news-date">${publishDate}</span>
                </div>
                <p>${shortContent}</p>
                <button class="btn btn-secondary-small">Read Full Article</button>
            `;
            container.appendChild(card);
        });

    } catch (error) {
        console.error("Error fetching public news:", error);
        container.innerHTML = `<p style="text-align: center; color: red;">⚠️ Failed to load news. Check API on port 8081. (${error.message})</p>`;
    }
}


// -----------------------------------------------------------------------------------
// --- 4. BUDGET LOADING FUNCTIONS ---

function loadStateBudget() {
    const detailsContainer = document.getElementById('stateBudgetDetails');
    if (!detailsContainer) return;

    fetch(`${BUDGET_API_URL}/state`)
        .then(response => {
            if (!response.ok) throw new Error(`HTTP Status: ${response.status}`);
            return response.json();
        })
        .then(data => {
            if (data && data.length > 0) {
                const budget = data[0]; 
                detailsContainer.innerHTML = `
                    <h3>Budget Year: ${budget.year || 'N/A'}</h3>
                    <p>Total Allocation: <span style="color: #00796b; font-weight: 700;">₹ ${budget.allocationCrores.toLocaleString('en-IN')} Crores</span></p>
                    <p><strong>Highlights:</strong> ${budget.purpose || 'No description available.'}</p>
                `;
            } else {
                detailsContainer.innerHTML = "<p>No recent State Budget data available.</p>";
            }
        })
        .catch(error => {
            console.error('Error fetching state budget:', error);
            detailsContainer.innerHTML = "<p style='color: red;'>Error loading State Budget data. Ensure API is running.</p>";
        });
}

function loadLocalBudget(municipalityName, budgetYear) {
    const cardsContainer = document.getElementById('departmentCards');
    const titleElement = document.getElementById('localBudgetTitle');
    if (!cardsContainer || !titleElement) return;

    cardsContainer.innerHTML = '<p>Loading allocations...</p>';
    titleElement.textContent = `${municipalityName} - Year ${budgetYear}`;

    // Note: The API must be ready to handle the municipality NAME (not ID) in the request.
    const API_URL = `${BUDGET_API_URL}/local?mName=${municipalityName}&year=${budgetYear}`;
    
    // USING DUMMY DATA HERE UNTIL YOUR API IS READY
    const dummyAllocations = [
        { departmentName: "Public Works & Roads", allocationCrores: 450.00, purpose: "Pothole repair, new drainage systems." },
        { departmentName: "Sanitation & Waste Mgmt", allocationCrores: 210.50, purpose: "Purchase of new trash compactors and recycling education." },
        { departmentName: "Education & Libraries", allocationCrores: 135.75, purpose: "School renovation and digital library expansion." },
    ];
    
    // Simulate API call delay
    setTimeout(() => {
        cardsContainer.innerHTML = ''; 
        if (!dummyAllocations || dummyAllocations.length === 0) {
            cardsContainer.innerHTML = `<p>No departmental allocations found for ${municipalityName} in ${budgetYear}.</p>`;
            return;
        }

        dummyAllocations.forEach(alloc => {
            const imageSrc = 'images/default_municipal_task.jpg'; // Using a generic placeholder image
            const card = document.createElement('div');
            card.className = 'budget-card';
            card.innerHTML = `
                <img src="${imageSrc}" alt="${alloc.departmentName} image">
                <div class="card-content">
                    <h4>${alloc.departmentName}</h4>
                    <p class="allocation-details">₹ ${alloc.allocationCrores.toLocaleString('en-IN')} Crores</p>
                    <p>${alloc.purpose}</p>
                </div>
            `;
            cardsContainer.appendChild(card);
        });
    }, 500); // end of simulation
    
    /* // ACTUAL FETCH CODE WHEN READY (UNCOMMENT THIS)
    fetch(API_URL)
        .then(response => {
            if (!response.ok) throw new Error(`HTTP Status: ${response.status}`);
            return response.json();
        })
        .then(allocations => {
            // ... rendering logic using allocations ...
        })
        .catch(error => {
            console.error('Error fetching local budget:', error);
            cardsContainer.innerHTML = `<p style='color: red;'>Error loading local budget data. Ensure API is running and data exists.</p>`;
        });
    */
}

function loadLocalBudgetFromUI() {
    const mNameSelect = document.getElementById('municipalitySelect');
    const yearSelect = document.getElementById('yearSelect');
    
    if (mNameSelect && yearSelect) {
        const mName = mNameSelect.value;
        const year = yearSelect.value;
        
        if (mName) {
            loadLocalBudget(mName, year); 
        }
    }
}


// -----------------------------------------------------------------------------------
// --- 5. PROJECTS LOADING FUNCTION (Uses Dummy Data) ---

function loadProjects() {
    const headerElement = document.getElementById('projects-municipality-header');
    const projectsContainer = document.getElementById('projects-container');
    
    if (!headerElement || !projectsContainer) return;

    // 1. Update the Header with the current Municipality Name
    headerElement.innerHTML = `
        Ongoing projects in your Municipality - 
        <span style="color: var(--primary-color);">${USER_MUNICIPALITY}</span>
    `;

    // 2. Placeholder Data (Keep this until backend is ready)
    const currentProjects = [
        {
            id: 101,
            name: "Smart Drainage Overhaul Phase 3",
            description: "Upgrading colonial-era storm water drainage systems for flood mitigation.",
            location: "Main Street, Sector 4 & 5",
            allottedAmount: 1250.50, // in Lakhs
            spentAmount: 890.25,
            image: 'images/project-drainage.png' 
        },
        {
            id: 102,
            name: "Digital Traffic Signage Deployment",
            description: "Installing automated digital information boards at all major junctions to improve traffic flow.",
            location: "City Central Business District",
            allottedAmount: 520.00,
            spentAmount: 480.00,
            image: 'images/project-traffic.png' 
        },
        {
            id: 103,
            name: "Community Park Renovation",
            description: "Full landscape and facility renewal for the largest green space in the area, including new play areas.",
            location: "Old Town Park near Residential Tower 12",
            allottedAmount: 310.75,
            spentAmount: 150.00,
            image: 'images/project-park.png' 
        }
    ];

    projectsContainer.innerHTML = ''; 

    if (currentProjects.length === 0) {
        projectsContainer.innerHTML = `<p style="text-align: center; padding: 40px; color: #555;">No current ongoing projects found in ${USER_MUNICIPALITY}.</p>`;
        return;
    }
    
    // 3. Render the Project Cards
    currentProjects.forEach(project => {
        const imageUrl = project.image && project.image.includes('/')
                             ? project.image 
                             : 'https://via.placeholder.com/350x220?text=Municipal+Project'; 

        const card = document.createElement('div');
        card.className = 'project-card';
        card.innerHTML = `
            <img src="${imageUrl}" alt="${project.name} photo" class="project-image">
            <div class="project-content">
                <h4>${project.name}</h4>
                <p class="project-location"><i class="fas fa-map-marker-alt"></i> ${project.location}</p>
                <p style="margin-top: 10px;">${project.description}</p>
                
                <div class="project-details">
                    <div class="detail-item">
                        <strong>Allotted Amount (₹ Lakhs)</strong>
                        <span class="amount">₹ ${project.allottedAmount.toLocaleString('en-IN', { minimumFractionDigits: 2 })}</span>
                    </div>
                    <div class="detail-item">
                        <strong>Spent So Far (₹ Lakhs)</strong>
                        <span class="amount">₹ ${project.spentAmount.toLocaleString('en-IN', { minimumFractionDigits: 2 })}</span>
                    </div>
                </div>
            </div>
        `;
        projectsContainer.appendChild(card);
    });
}


// -----------------------------------------------------------------------------------
// --- 6. DATA INITIALIZATION FUNCTIONS ---

async function fetchMunicipalities() {
    const stateInchargeElement = document.getElementById('state-incharge'); 
    const signupMunicipality = document.getElementById('signup-municipality');
    const budgetMunicipalitySelect = document.getElementById('municipalitySelect');
    
    // Placeholder data for both signup and budget dropdowns
    const municipalities = [
        { id: 1, name: 'Municipal Ward 42' }, 
        { id: 2, name: 'Coastal Region Municipality' },
        { id: 3, name: 'Mountain District Municipality' },
    ];
    
    // 1. API Status Check (Kept as before)
    if (stateInchargeElement) {
        const apiURL = `${BASE_API_URL}/citizen/test`; 
        // ... (API fetch logic) ...
        try {
            stateInchargeElement.textContent = 'Overall State Incharge: Checking API connection...';
            const response = await fetch(apiURL, { method: 'GET', cache: 'no-cache' }); 
            if (!response.ok) {
                throw new Error(`HTTP Error: Could not connect to the API. Status: ${response.status}`);
            }
            const data = await response.json(); 
            console.log('✅ API Connection Successful! Backend responded:', data); 
            stateInchargeElement.textContent = 'Overall State Incharge: Live Data Stream Active';
        } catch (error) {
            console.error('❌ Network or Fetch Error:', error);
            stateInchargeElement.textContent = 
                '⚠️ API Connection FAILED. Check console. Is the Spring Boot API running on Port 8081?';
        }
    }
    
    // 2. Populate BOTH municipality dropdowns
    [signupMunicipality, budgetMunicipalitySelect].forEach(selectElement => {
        if (selectElement) {
            selectElement.innerHTML = '<option value="" disabled selected>Select Municipality</option>';
            municipalities.forEach(m => {
                const option = document.createElement('option');
                option.value = m.name; 
                option.textContent = m.name;
                selectElement.appendChild(option);
            });
        }
    });

    // 3. Set the default budget selection
    setBudgetMunicipalityDefault();
}


function setBudgetMunicipalityDefault() {
    const budgetMunicipalitySelect = document.getElementById('municipalitySelect');
    
    if (budgetMunicipalitySelect && USER_MUNICIPALITY !== "Central Zone (Default)") {
        let found = false;
        // Find the option whose value matches the logged-in user's municipality
        Array.from(budgetMunicipalitySelect.options).forEach(option => {
            if (option.value === USER_MUNICIPALITY) {
                budgetMunicipalitySelect.value = USER_MUNICIPALITY;
                found = true;
            }
        });
        
        // If the municipality isn't in the list, select the first actual option
        if (!found && budgetMunicipalitySelect.options.length > 1) {
             budgetMunicipalitySelect.selectedIndex = 1;
        }
    }
}


// -----------------------------------------------------------------------------------
// --- 7. DOM CONTENT LOADED EVENT HANDLERS ---
document.addEventListener('DOMContentLoaded', () => {
    // MODAL/TAB LOGIC SETUP
    const authModal = document.getElementById('auth-modal');
    const loginBtn = document.getElementById('login-btn');
    const closeBtn = document.querySelector('.close-btn');
    const tabLogin = document.getElementById('tab-login');
    const tabSignup = document.getElementById('tab-signup');
    const loginForm = document.getElementById('login-form');
    const signupForm = document.getElementById('signup-form');
    const logoutBtn = document.getElementById('logout-btn');
    
    if (loginBtn) {
        loginBtn.addEventListener('click', () => {
            if (authModal) authModal.style.display = 'block';
        });
    }

    if (closeBtn) {
        closeBtn.addEventListener('click', () => {
            if (authModal) authModal.style.display = 'none';
        });
    }

    if (window.onclick) {
        window.onclick = function(event) {
            if (event.target === authModal) {
                if (authModal) authModal.style.display = 'none';
            }
        };
    }
    
    if (tabLogin && tabSignup && loginForm && signupForm) {
        tabLogin.addEventListener('click', () => {
            tabLogin.classList.add('active');
            tabSignup.classList.remove('active');
            loginForm.style.display = 'block';
            signupForm.style.display = 'none';
        });

        tabSignup.addEventListener('click', () => {
            tabSignup.classList.add('active');
            tabLogin.classList.remove('active');
            loginForm.style.display = 'none';
            signupForm.style.display = 'block';
        });
    }
    
    if (logoutBtn) {
        logoutBtn.addEventListener('click', handleLogout);
    }
    
    // COMPLAINT/FEEDBACK TABS
    const tabComplaint = document.getElementById('tab-complaint');
    const tabFeedback = document.getElementById('tab-feedback');
    const complaintFormContainer = document.getElementById('complaint-form-container');
    const feedbackFormContainer = document.getElementById('feedback-form-container');

    if (tabComplaint && tabFeedback && complaintFormContainer && feedbackFormContainer) {
        tabComplaint.addEventListener('click', () => {
            tabComplaint.classList.add('active');
            tabFeedback.classList.remove('active');
            complaintFormContainer.classList.remove('hidden');
            feedbackFormContainer.classList.add('hidden');
        });

        tabFeedback.addEventListener('click', () => {
            tabFeedback.classList.add('active');
            tabComplaint.classList.remove('active');
            complaintFormContainer.classList.add('hidden');
            feedbackFormContainer.classList.remove('hidden');
        });
    }

    // AUTHENTICATION LOGIC (Dummy/Placeholder)
    const loginFormElement = document.getElementById('login-form');
    if (loginFormElement) {
        loginFormElement.addEventListener('submit', (e) => {
            e.preventDefault();
            // Dummy Login: Simulates a successful login
            const email = document.getElementById('login-email').value;
            const userName = email.split('@')[0]; // Simple name extraction
            
            // NOTE: Replace this with your actual API call and response parsing!
            handleLoginSuccess({ name: userName, municipality: 'Municipal Ward 42' }); 
        });
    }
    
    // NAVIGATION LOGIC
    document.querySelectorAll('nav a').forEach(link => {
        if (link.hasAttribute('data-section')) {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                showSection(link.getAttribute('data-section'));
            });
        }
    });

    // INITIAL DATA LOAD SEQUENCE
    checkServerLoginStatus();
    fetchMunicipalities(); 
    fetchNewsForTicker(); 
    
    // *** NEW: Load public news if on the homepage (public-hero exists) ***
    if (document.getElementById('public-hero')) {
        loadPublicNews(); 
    }
});