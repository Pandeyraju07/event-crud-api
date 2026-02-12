const API = "http://localhost:8080/api/events";

let currentPage = 0;
let pageSize = 5;
let chart;

async function loadEvents() {

    const search = document.getElementById("search").value;
    const status = document.getElementById("statusFilter").value;
    const category = document.getElementById("categoryFilter").value;

    const url = `${API}?page=${currentPage}&size=${pageSize}
        &search=${search}&status=${status}&category=${category}`;

    const res = await fetch(url);
    const data = await res.json();

    renderTable(data.content);
    renderPagination(data);
    loadDashboardStats();
    loadRevenueChart();
}

function renderTable(events) {

    const table = document.getElementById("eventTable");
    table.innerHTML = "";

    events.forEach(e => {

        const sold = e.totalSeats - e.availableSeats;
        const revenue = e.ticketPrice * sold;

        table.innerHTML += `
        <tr>
            <td>${e.title}</td>
            <td>${e.status}</td>
            <td>${e.eventDate}</td>
            <td>${sold}/${e.totalSeats}</td>
            <td>₹${revenue}</td>
            <td>
                <button class="btn btn-sm btn-info"
                        onclick="bookSeats(${e.eventId})">
                    Book
                </button>

                <button class="btn btn-sm btn-warning"
                        onclick="editEvent(${e.eventId})">
                    Edit
                </button>

                <button class="btn btn-sm btn-danger"
                        onclick="deleteEvent(${e.eventId})">
                    Delete
                </button>
            </td>
        </tr>`;
    });
}

function renderPagination(data) {

    const pagination = document.getElementById("pagination");
    pagination.innerHTML = "";

    for (let i = 0; i < data.totalPages; i++) {
        pagination.innerHTML += `
        <li class="page-item ${i === data.number ? 'active' : ''}">
            <a class="page-link"
               href="#"
               onclick="changePage(${i})">${i + 1}</a>
        </li>`;
    }
}

function changePage(page) {
    currentPage = page;
    loadEvents();
}

async function loadDashboardStats() {

    const res = await fetch(`${API}/dashboard/stats`);
    const data = await res.json();

    document.getElementById("totalEvents").innerText =
        data.totalEvents;

    document.getElementById("activeEvents").innerText =
        data.activeEvents;

    document.getElementById("totalRevenue").innerText =
        "₹" + data.totalRevenue;
}

async function loadRevenueChart() {

    const res = await fetch(`${API}/dashboard/revenue`);
    const data = await res.json();

    const labels = data.map(d => d.category);
    const values = data.map(d => d.revenue);

    if (chart) chart.destroy();

    chart = new Chart(
        document.getElementById("revenueChart"),
        {
            type: "bar",
            data: {
                labels: labels,
                datasets: [{
                    label: "Revenue",
                    data: values,
                    backgroundColor: "#0d6efd"
                }]
            }
        }
    );
}

async function bookSeats(id) {
    const seats = prompt("Enter seats to book:");

    if (!seats) return;

    await fetch(`${API}/${id}/book?seats=${seats}`, {
        method: "POST"
    });

    loadEvents();
}

async function deleteEvent(id) {
    await fetch(`${API}/${id}`, { method: "DELETE" });
    loadEvents();
}

function openCreateModal() {
    new bootstrap.Modal(
        document.getElementById("eventModal")
    ).show();
}

async function editEvent(id) {

    const res = await fetch(`${API}/${id}`);
    const e = await res.json();

    document.getElementById("eventId").value = e.eventId;
    document.getElementById("title").value = e.title;
    document.getElementById("category").value = e.category;
    document.getElementById("location").value = e.location;
    document.getElementById("eventDate").value = e.eventDate;
    document.getElementById("eventTime").value = e.eventTime;
    document.getElementById("ticketPrice").value = e.ticketPrice;
    document.getElementById("totalSeats").value = e.totalSeats;
    document.getElementById("status").value = e.status;

    openCreateModal();
}

document.getElementById("eventForm")
    .addEventListener("submit", async function (e) {

        e.preventDefault();

        const id = document.getElementById("eventId").value;

        const payload = {
            title: title.value,
            category: category.value,
            location: location.value,
            eventDate: eventDate.value,
            eventTime: eventTime.value,
            ticketPrice: ticketPrice.value,
            totalSeats: totalSeats.value,
            status: status.value
        };

        if (id) {
            await fetch(`${API}/${id}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
        } else {
            await fetch(API, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload)
            });
        }

        loadEvents();
    });

window.onload = loadEvents;

function toggleDarkMode() {
    document.body.classList.toggle("dark-mode");

    const isDark = document.body.classList.contains("dark-mode");
    localStorage.setItem("darkMode", isDark);
}

window.addEventListener("load", () => {
    const darkMode = localStorage.getItem("darkMode") === "true";
    if (darkMode) {
        document.body.classList.add("dark-mode");
    }
});
