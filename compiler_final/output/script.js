// Store for application state
const store = {
};

// Function to select a product
function selectProduct(index) {
  store.selectedProduct = store.images[index];
  updateSelectedProduct();
}

    let images = [{name: "Laptop Pro 15", source: ".././assets/1.jpg", details: "High-performance laptop for professionals and gamers."}, {name: "Wireless Headphones", source: ".././assets/2.jpg", details: "Noise-cancelling wireless headphones with long battery life."}, {name: "Smartwatch Series 5", source: ".././assets/3.jpg", details: "Track your fitness, heart rate, and notifications on the go."}];
    let selectedProduct = null;
    function selectProduct(index) {
    selectedProduct = images[index];
    updateSelectedProduct(); 
    }


function populateImages() {
  const container = document.getElementById('images-container');
  container.innerHTML = '';
  images.forEach((assets, index) => {
    const div = document.createElement('div');
    div.className = 'item';
    div.onclick = () => selectProduct(index);
    div.innerHTML = `<p>${assets.name}</p><img src="${assets.source}" alt="${assets.name}" style="width: 100px; display: block;">`;
    container.appendChild(div);
  });
}
function updateSelectedProduct() {
  const container = document.getElementById('selectedProduct-container');
  if (selectedProduct) {
    container.style.display = 'block';
    document.getElementById('interpolation-selectedProductname').textContent = selectedProduct.name;
    document.getElementById('interpolation-selectedProductdetails').textContent = selectedProduct.details;
    document.getElementById('selectedProduct-image').src = selectedProduct.source;
    document.getElementById('selectedProduct-image').alt = selectedProduct.name;
    
    // Button opens new tab with product info
    const btn = document.getElementById('selectedProduct-open-btn');
    btn.onclick = () => {
      const newWin = window.open('', '_blank');
      newWin.document.write(`
        <html>
        <head><title>${selectedProduct.name}</title></head>
        <body>
          <h2>${selectedProduct.name}</h2>
          <img src='${selectedProduct.source}' alt='${selectedProduct.name}' style='width:300px; display:block; margin-bottom:10px;'>
          <p>${selectedProduct.details}</p>
        </body>
        </html>`);
      newWin.document.close();
    };
  } else {
    container.style.display = 'none';
  }
}


// Initialize the page
document.addEventListener('DOMContentLoaded', function() {
  populateImages();
  updateSelectedProduct();
});
