#include <iostream>
#include <string>

using namespace std;

void generate7BitCode(string bit) {
    int d4 = bit[0]-'0', d3 = bit[1]-'0', d2 = bit[2]-'0', d1 = bit[3]-'0';
    
    int r1 = d1 ^ d2 ^ d4;
    int r2 = d1 ^ d3 ^ d4;
    int r3 = d2 ^ d3 ^ d4;

    cout << "\n--- Generating 7-bit Codeword ---\n";
    cout << "Parity Bits: R1=" << r1 << ", R2=" << r2 << ", R4=" << r3 << "\n";
    cout << "Codeword: " << d4 << d3 << d2 << r3 << d1 << r2 << r1 << "\n";
}

void generate11BitCode(string bit) {
    int d7 = bit[0]-'0', d6 = bit[1]-'0', d5 = bit[2]-'0', d4 = bit[3]-'0';
    int d3 = bit[4]-'0', d2 = bit[5]-'0', d1 = bit[6]-'0';

    int r1 = d1 ^ d2 ^ d4 ^ d5 ^ d7;
    int r2 = d1 ^ d3 ^ d4 ^ d6 ^ d7;
    int r3 = d2 ^ d3 ^ d4;
    int r4 = d5 ^ d6 ^ d7;

    cout << "\n--- Generating 11-bit Codeword ---\n";
    cout << "Parity Bits: R1=" << r1 << ", R2=" << r2 << ", R4=" << r3 << ", R8=" << r4 << "\n";
    cout << "Codeword: " << d7 << d6 << d5 << r4 << d4 << d3 << d2 << r3 << d1 << r2 << r1 << "\n";
}

void check7BitCode(string bit) {
    int b[8];
    b[7] = bit[0]-'0'; b[6] = bit[1]-'0'; b[5] = bit[2]-'0'; b[4] = bit[3]-'0';
    b[3] = bit[4]-'0'; b[2] = bit[5]-'0'; b[1] = bit[6]-'0';

    int c1 = b[1] ^ b[3] ^ b[5] ^ b[7];
    int c2 = b[2] ^ b[3] ^ b[6] ^ b[7];
    int c3 = b[4] ^ b[5] ^ b[6] ^ b[7];

    int error_pos = (c3 * 4) + (c2 * 2) + (c1 * 1);

    cout << "\n--- Checking 7-bit Codeword ---\n";
    cout << "Syndrome: C1=" << c1 << ", C2=" << c2 << ", C4=" << c3 << "\n";

    if (error_pos == 0) {
        cout << "Status: No errors.\nDataword: " << b[7] << b[6] << b[5] << b[3] << "\n";
    } else {
        cout << "Status: Error at bit position " << error_pos << "!\n";
        b[error_pos] ^= 1;
        cout << "Corrected Dataword: " << b[7] << b[6] << b[5] << b[3] << "\n";
    }
}

void check11BitCode(string bit) {
    int b[12];
    for(int i = 0, pos = 11; i < 11; i++, pos--) {
        b[pos] = bit[i] - '0';
    }

    int c1 = b[1] ^ b[3] ^ b[5] ^ b[7] ^ b[9] ^ b[11];
    int c2 = b[2] ^ b[3] ^ b[6] ^ b[7] ^ b[10] ^ b[11];
    int c3 = b[4] ^ b[5] ^ b[6] ^ b[7];
    int c4 = b[8] ^ b[9] ^ b[10] ^ b[11];
    
    int error_pos = (c4 * 8) + (c3 * 4) + (c2 * 2) + (c1 * 1);

    cout << "\n--- Checking 11-bit Codeword ---\n";
    cout << "Syndrome: C1=" << c1 << ", C2=" << c2 << ", C4=" << c3 << ", C8=" << c4 << "\n";

    if (error_pos == 0) {
        cout << "Status: No errors.\nDataword: " 
             << b[11] << b[10] << b[9] << b[7] << b[6] << b[5] << b[3] << "\n";
    } else {
        cout << "Status: Error at bit position " << error_pos << "!\n";
        b[error_pos] ^= 1;
        cout << "Corrected Dataword: " 
             << b[11] << b[10] << b[9] << b[7] << b[6] << b[5] << b[3] << "\n";
    }
}

int main() {
    string bit;
    cout << "Enter Dataword or Codeword (4, 7, or 11 bits): ";
    cin >> bit;

    switch(bit.size()) {
        case 4:
            generate7BitCode(bit);
            break;
        case 7:
            generate11BitCode(bit);
            check7BitCode(bit);
            break;
        case 11:
            check11BitCode(bit);
            break;
        default:
            cout << "\nInvalid length. Enter 4, 7, or 11 bits.\n";
            break;
    }

    return 0;
}