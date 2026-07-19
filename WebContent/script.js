const pages = document.querySelectorAll(".page");
const navButtons = document.querySelectorAll(".nav-btn");
const voterNav = document.querySelectorAll(".voter-nav");
const adminNav = document.querySelectorAll(".admin-nav");

const voteList = document.getElementById("voteList");
const candidateCards = document.getElementById("candidateCards");
const searchInput = document.getElementById("searchInput");
const confirmModal = document.getElementById("confirmModal");
const confirmText = document.getElementById("confirmText");

let loginRole = "voter";
let selectedCandidate = null;
let hasVoted = false;
let electionOpen = true;

let candidates = [
  {
    name: "Ava Thompson",
    party: "Unity Party",
    bio: "Focused on education, transparency, and student welfare.",
    votes: 280
  },
  {
    name: "Liam Carter",
    party: "Progress Alliance",
    bio: "Committed to digital transformation and fair representation.",
    votes: 210
  },
  {
    name: "Sophia Williams",
    party: "Future Voice",
    bio: "Promotes innovation, inclusion, and better campus services.",
    votes: 190
  },
  {
    name: "Noah Johnson",
    party: "People First",
    bio: "Focused on accountability, accessibility, and community support.",
    votes: 160
  },
  {
    name: "Mia Davis",
    party: "Reform Group",
    bio: "Dedicated to improving facilities and communication.",
    votes: 140
  },
  {
    name: "Ethan Brown",
    party: "Vision Party",
    bio: "Supports leadership, teamwork, and responsible decision-making.",
    votes: 125
  },
  {
    name: "Isabella Moore",
    party: "Action Team",
    bio: "Focused on practical solutions and student engagement.",
    votes: 95
  },
  {
    name: "James Wilson",
    party: "Forward Bloc",
    bio: "Advocates modernization, fairness, and strong leadership.",
    votes: 70
  },
  {
    name: "Olivia Taylor",
    party: "New Era",
    bio: "Promotes equal opportunity and active participation.",
    votes: 55
  },
  {
    name: "Benjamin Lee",
    party: "Trust Party",
    bio: "Focused on honesty, service, and responsible governance.",
    votes: 45
  }
];

function setLoginRole(role, clickedButton) {
  loginRole = role;

  document.querySelectorAll(".login-tab").forEach(tab => {
    tab.classList.remove("active");
  });

  clickedButton.classList.add("active");

  document.getElementById("loginTitle").textContent =
    role === "admin" ? "Admin Login" : "Welcome Back";

  document.getElementById("loginSubtitle").textContent =
    role === "admin"
      ? "Login to manage election operations"
      : "Login to continue to your dashboard";

  document.getElementById("loginDemo").textContent =
    role === "admin"
      ? "Demo: enter any admin email and password"
      : "Demo: enter any email and password";
}

function showPage(pageId) {
  pages.forEach(page => page.classList.remove("active"));
  document.getElementById(pageId).classList.add("active");

  const navbar = document.getElementById("mainNavbar");

  if (pageId === "login") {
    navbar.classList.add("hidden");
  } else {
    navbar.classList.remove("hidden");
  }

  navButtons.forEach(button => {
    button.classList.toggle("active", button.dataset.page === pageId);
  });
}

function configureNavbarForRole() {
  if (loginRole === "admin") {
    voterNav.forEach(item => item.classList.add("hidden"));
    adminNav.forEach(item => item.classList.remove("hidden"));

    document.getElementById("userAvatar").textContent = "AD";
    document.getElementById("userName").textContent = "Admin";
  } else {
    adminNav.forEach(item => item.classList.add("hidden"));
    voterNav.forEach(item => item.classList.remove("hidden"));

    const name = localStorage.getItem("userName") || "Voter";
    document.getElementById("userName").textContent = name;
    document.getElementById("dashboardUserName").textContent = name;

    document.getElementById("userAvatar").textContent = name
      .split(" ")
      .map(word => word[0])
      .join("")
      .toUpperCase()
      .substring(0, 2);
  }
}

function login() {
  const email = document.getElementById("email").value.trim();
  const password = document.getElementById("password").value.trim();
  const error = document.getElementById("loginError");

  if (!email || !password) {
    error.textContent = "Please enter your email and password.";
    return;
  }

  const formData = new URLSearchParams();
  formData.append("email", email);
  formData.append("password", password);
  formData.append("role", loginRole);

  fetch("login", {
      method: "POST",
      body: formData
  })
  .then(response => response.json())
  .then(data => {
    if (data.status === "success") {
      localStorage.setItem("userName", data.name || "User");
      error.textContent = "";

      configureNavbarForRole();

      if (data.role === "admin") {
        showPage("adminDashboard");
      } else {
        showPage("dashboard");
      }

    } else {
      error.textContent = data.message;
    }
  })
  .catch(() => {
    error.textContent = "Unable to connect to server.";
  });
}

function renderCandidateCards() {
  const searchValue = searchInput.value.toLowerCase();

  candidateCards.innerHTML = "";

  candidates
    .filter(candidate =>
      candidate.name.toLowerCase().includes(searchValue) ||
      candidate.party.toLowerCase().includes(searchValue)
    )
    .forEach(candidate => {
      const card = document.createElement("div");
      card.className = "candidate-card";

      card.innerHTML = `
        <h3>${candidate.name}</h3>
        <p><strong>Party:</strong> ${candidate.party}</p>
        <p>${candidate.bio}</p>
      `;

      candidateCards.appendChild(card);
    });
}

function renderVoteTable() {
  voteList.innerHTML = "";

  candidates.forEach((candidate, index) => {
    const row = document.createElement("div");
    row.className = "evm-row";

    row.innerHTML = `
      <div class="evm-number">${index + 1}</div>
      <div class="evm-candidate-info">
        <strong>${candidate.name}</strong>
        <span>${candidate.party}</span>
      </div>
      <div class="evm-indicator"></div>
      <button class="evm-vote-btn" type="button">Vote</button>
      <input type="radio" name="candidate" value="${candidate.id}" hidden>
    `;

    row.querySelector(".evm-vote-btn").addEventListener("click", () => {
      if (!electionOpen) {
        alert("Voting is currently closed.");
        return;
      }

      if (hasVoted) {
        alert("You have already submitted your vote.");
        return;
      }

      selectedCandidate = candidate;
      row.querySelector('input[name="candidate"]').checked = true;

      document.querySelectorAll(".evm-row").forEach(item => {
        item.classList.remove("selected");
      });

      row.classList.add("selected");
    });

    voteList.appendChild(row);
  });
}

function openConfirmModal() {
  if (!electionOpen) {
    alert("Voting is currently closed.");
    return;
  }

  if (hasVoted) {
    alert("Your vote has already been submitted.");
    return;
  }

  if (!selectedCandidate) {
    alert("Please select a candidate first.");
    return;
  }

  confirmText.textContent = `You selected ${selectedCandidate.name} from the ${selectedCandidate.party}. Do you want to submit this vote?`;
  confirmModal.classList.add("active");
}

function closeConfirmModal() {
  confirmModal.classList.remove("active");
}

function submitVote() {
    const selected = document.querySelector('input[name="candidate"]:checked');

    if (!selected) {
        alert("Please select a candidate before submitting your vote.");
        return;
    }

    const candidateId = selected.value;
    const candidate = candidates.find(c => c.id == candidateId);

    const voterId = localStorage.getItem("voterId") || prompt("Enter your Voter ID:");
    const electionId = candidate.electionId;

    fetch("vote", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body:
            "voterId=" + voterId +
            "&candidateId=" + candidateId +
            "&electionId=" + electionId
    })
    .then(response => response.text())
    .then(data => {
        alert(data);

        if (data.includes("successfully")) {
            showPage("thanks");
        }
    })
    .catch(error => {
        console.error(error);
        alert("Error while submitting vote");
    });
}

function addCandidate() {

    const voterId = document.getElementById("candidateVoterId").value;
    const electionId = document.getElementById("candidateElectionId").value;
    const positionId = document.getElementById("candidatePositionId").value;
    const manifesto = document.getElementById("candidateManifesto").value;

    fetch("addCandidate", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body:
            "voterId=" + voterId +
            "&electionId=" + electionId +
            "&positionId=" + positionId +
            "&manifesto=" + encodeURIComponent(manifesto)
    })
    .then(response => response.text())
    .then(data => {
        alert(data);
        loadCandidatesFromDatabase();
    })
    .catch(error => {
        console.error(error);
    });
}

function deleteCandidate(candidateId) {
    if (!confirm("Are you sure you want to delete this candidate?")) {
        return;
    }

    fetch("deleteCandidate", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: "candidateId=" + candidateId
    })
    .then(response => response.text())
    .then(data => {
        alert(data);
        loadCandidatesFromDatabase();
    })
    .catch(error => {
        console.error(error);
    });
}

function renderAdminCandidateList() {
  const list = document.getElementById("adminCandidateList");
  list.innerHTML = "";

  candidates.forEach((candidate, index) => {
    const item = document.createElement("div");
    item.className = "admin-item";

    item.innerHTML = `
      <div>
        <strong>${candidate.name}</strong>
        <p>${candidate.party}</p>
      </div>
      <button class="delete-btn" onclick="deleteCandidate(${candidate.id})">Delete</button>
    `;

    list.appendChild(item);
  });
}

function renderResults() {
  fetch("results")
    .then(response => response.json())
    .then(results => {
      const resultsList = document.getElementById("resultsList");
      resultsList.innerHTML = "";

      const maxVotes = Math.max(...results.map(result => result.votes), 1);

      if (results.length > 0) {
        const winner = results[0];

        const winnerBox = document.createElement("div");
        winnerBox.className = "winner-box professional-winner";

        winnerBox.innerHTML = `
          <div class="winner-icon">
            <i class="fa-solid fa-trophy"></i>
          </div>
          <div>
            <span>Leading Candidate</span>
            <h2>${winner.name}</h2>
            <p>${winner.votes} Votes</p>
          </div>
        `;

        resultsList.appendChild(winnerBox);
      }

      results.forEach((result, index) => {
        const percentage = Math.round((result.votes / maxVotes) * 100);

        const item = document.createElement("div");
        item.className = "result-item professional-result";

        item.innerHTML = `
          <div class="rank-badge">#${index + 1}</div>

          <div class="result-details">
            <div class="result-top">
              <span>${result.name}</span>
              <strong>${result.votes} votes</strong>
            </div>

            <p>${result.manifesto}</p>

            <div class="result-bar">
              <div style="width: ${percentage}%"></div>
            </div>

            <small>${percentage}% of leading vote count</small>
          </div>
        `;

        resultsList.appendChild(item);
      });
    });
}

function toggleElectionStatus() {
  electionOpen = !electionOpen;

  const status = document.getElementById("electionStatus");
  status.textContent = electionOpen ? "Open" : "Closed";
  status.className = electionOpen ? "submitted" : "pending";
}

function refreshAllCandidateViews() {
  document.getElementById("candidateCount").textContent = candidates.length;
  document.getElementById("adminCandidateCount").textContent = candidates.length;

  renderCandidateCards();
  renderVoteTable();
  renderAdminCandidateList();
  renderResults();
  loadVotersFromDatabase();
}

navButtons.forEach(button => {
  button.addEventListener("click", () => {
    showPage(button.dataset.page);
  });
});

loadCandidatesFromDatabase();

function toggleUserMenu() {
  document.getElementById("userMenu").classList.toggle("show");
}

function logout(event) {
  event.stopPropagation();

  fetch("logout", {
    method: "POST"
  })
  .then(response => response.json())
  .then(data => {
    if (data.status === "success") {
      document.getElementById("userMenu").classList.remove("show");

      showPage("login");

      document.getElementById("mainNavbar").classList.add("hidden");

      document.getElementById("email").value = "";
      document.getElementById("password").value = "";
    }
  });
}

function loadCandidatesFromDatabase() {
  fetch("candidates")
    .then(response => response.json())
    .then(data => {
      candidates = data;
      refreshAllCandidateViews();
    })
    .catch(error => {
      console.error("Failed to load candidates:", error);
    });
}

function loadVotersFromDatabase() {
  fetch("voters")
    .then(response => response.json())
    .then(data => {
      renderAdminVoterList(data);
    })
    .catch(error => {
      console.error("Failed to load voters:", error);
    });
}

function renderAdminVoterList(voters) {
  const list = document.getElementById("adminVoterList");
  if (!list) return;

  list.innerHTML = "";

  voters.forEach(voter => {
    const item = document.createElement("div");
    item.className = "admin-item";

    item.innerHTML = `
      <div>
        <strong>${voter.name}</strong>
        <p>${voter.email}</p>
        <div class="voter-meta">${voter.department} • ${voter.status}</div>
      </div>
      <button class="delete-btn" onclick="deleteVoter(${voter.id})">Delete</button>
    `;

    list.appendChild(item);
  });
}

function addVoter() {
  const name = document.getElementById("voterName").value.trim();
  const email = document.getElementById("voterEmail").value.trim();
  const department = document.getElementById("voterDepartment").value.trim();
  const password = document.getElementById("voterPassword").value.trim();

  if (!name || !email || !department || !password) {
    alert("Please fill all voter details.");
    return;
  }

  fetch("addVoter", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded"
    },
    body:
      "name=" + encodeURIComponent(name) +
      "&email=" + encodeURIComponent(email) +
      "&department=" + encodeURIComponent(department) +
      "&password=" + encodeURIComponent(password)
  })
  .then(response => response.text())
  .then(data => {
    alert(data);

    document.getElementById("voterName").value = "";
    document.getElementById("voterEmail").value = "";
    document.getElementById("voterDepartment").value = "";
    document.getElementById("voterPassword").value = "";

    loadVotersFromDatabase();
  })
  .catch(error => {
    console.error(error);
    alert("Error while adding voter");
  });
}

function deleteVoter(voterId) {
  if (!confirm("Are you sure you want to delete this voter?")) {
    return;
  }

  fetch("deleteVoter", {
    method: "POST",
    headers: {
      "Content-Type": "application/x-www-form-urlencoded"
    },
    body: "voterId=" + voterId
  })
  .then(response => response.text())
  .then(data => {
    alert(data);
    loadVotersFromDatabase();
  })
  .catch(error => {
    console.error(error);
    alert("Error while deleting voter");
  });
}