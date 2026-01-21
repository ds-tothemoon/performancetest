// k6 페이로드 생성 유틸리티

const adjectives = ['Premium', 'Standard', 'Basic', 'Pro', 'Lite', 'Advanced', 'Smart', 'Ultra', 'Mini', 'Max'];
const nouns = ['Laptop', 'Mouse', 'Keyboard', 'Monitor', 'Headset', 'Camera', 'Speaker', 'Table', 'Chair', 'Desk'];

function randomInt(min, max) {
    return Math.floor(Math.random() * (max - min + 1)) + min;
}

function randomItem(arr) {
    return arr[Math.floor(Math.random() * arr.length)];
}

// 랜덤 제품 이름 생성
export function generateProductName() {
    return `${randomItem(adjectives)} ${randomItem(nouns)} ${randomInt(1, 100)}`;
}

// 랜덤 가격 생성 (1000 ~ 100000)
export function generatePrice() {
    return randomInt(1000, 100000);
}

// 랜덤 설명 생성
export function generateDescription() {
    const descriptions = [
        'High quality product with excellent performance.',
        'Budget-friendly option for everyday use.',
        'Professional grade with advanced features.',
        'Compact and lightweight design.',
        'Durable and long-lasting material.',
    ];
    return randomItem(descriptions);
}

// 제품 생성용 페이로드
export function createProductPayload() {
    return JSON.stringify({
        name: generateProductName(),
        price: generatePrice(),
        description: generateDescription(),
    });
}

// 제품 수정용 페이로드
export function updateProductPayload() {
    return JSON.stringify({
        name: generateProductName(),
        price: generatePrice(),
        description: generateDescription(),
    });
}
