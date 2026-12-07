document.addEventListener('DOMContentLoaded', () => {
    fetchProfiles();
});

async function fetchProfiles() {
    try {
        const response = await fetch('/profiles');
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        const profiles = await response.json();
        displayProfiles(profiles);
    } catch (error) {
        console.error('Error fetching profiles:', error);
        document.getElementById('profiles-container').innerHTML = '<p>Unable to load profiles at this time.</p>';
    }
}

function displayProfiles(profiles) {
    const container = document.getElementById('profiles-container');
    container.innerHTML = ''; // Clear loading message

    profiles.forEach(profile => {
        const card = document.createElement('div');
        card.className = 'profile-card';
        
        // Use a placeholder if no image is provided
        const imgUrl = profile.imageUrl || 'https://via.placeholder.com/300x300?text=Profile';

        card.innerHTML = `
            <img src="${imgUrl}" alt="${profile.fullName}" class="profile-img">
            <div class="profile-info">
                <div class="profile-name">${profile.fullName}, ${profile.age}</div>
                <div class="profile-details">
                    ${profile.profession}<br>
                    ${profile.location}
                </div>
                <span class="tag">${profile.tag || 'Member'}</span>
            </div>
        `;
        container.appendChild(card);
    });
}