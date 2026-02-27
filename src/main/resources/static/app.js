async function loadProfiles() {
  const container = document.getElementById("profile-cards");
  if (!container) return;

  container.innerHTML = `<div class="card"><p>Loading profiles...</p></div>`;

  try {
    const res = await fetch("/profiles");
    if (!res.ok) throw new Error("Failed to load profiles");
    const profiles = await res.json();

    if (!profiles.length) {
      container.innerHTML = `<div class="card"><p>No profiles yet.</p></div>`;
      return;
    }

    container.innerHTML = profiles.map(p => `
      <article class="card">
        <div class="tag">${p.tag ?? "Featured"}</div>
        <h3>${p.fullName}, ${p.age}</h3>
        <div class="meta">${p.location}</div>
        <p>${p.profession}</p>
        <p class="meta">${p.education}</p>
        <button class="btn ghost">Send interest</button>
      </article>
    `).join("");
  } catch (err) {
    container.innerHTML = `<div class="card"><p>Could not load profiles. Please try again later.</p></div>`;
    console.error(err);
  }
}

loadProfiles();
