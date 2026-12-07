#include <iostream>
#include <vector>
#include <string>
#include <algorithm>

using namespace std;

const int BIT_WIDTH = 6;
const int LEFT_MARGIN = 8;

vector<string> createCanvas(int bits)
{
    return vector<string>(3,
        string(LEFT_MARGIN + bits * BIT_WIDTH + 2, ' '));
}

void horizontal(vector<string>& c, int row, int s, int e)
{
    for(int i=s;i<=e;i++)
        c[row][i]='-';
}

void vertical(vector<string>& c,int col,int r1,int r2)
{
    if(r1>r2) swap(r1,r2);

    for(int i=r1;i<=r2;i++)
        c[i][col]='|';
}

void print(const vector<string>& c,string name)
{
    cout<<"\n"<<name<<"\n";
    cout<<" +V "<<c[0]<<endl;
    cout<<" 0V "<<c[1]<<endl;
    cout<<" -V "<<c[2]<<endl;
}

// Generic NRZ (used for Unipolar and Polar NRZ-L)
void drawNRZ(string bits,int zeroRow,string title)
{
    vector<string> c=createCanvas(bits.length());

    int prev=-1;

    for(int i=0;i<bits.length();i++)
    {
        int x1=LEFT_MARGIN+i*BIT_WIDTH;
        int x2=x1+BIT_WIDTH-1;

        int row=(bits[i]=='1')?0:zeroRow;

        if(i && row!=prev)
            vertical(c,x1,prev,row);

        horizontal(c,row,x1,x2);

        prev=row;
    }

    print(c,title);
}

// Polar NRZ-I
void drawNRZI(string bits)
{
    vector<string> c=createCanvas(bits.length());

    int row=2;

    for(int i=0;i<bits.length();i++)
    {
        int x1=LEFT_MARGIN+i*BIT_WIDTH;
        int x2=x1+BIT_WIDTH-1;

        if(bits[i]=='1')
        {
            row=(row==0)?2:0;

            if(i)
                vertical(c,x1,0,2);
        }

        horizontal(c,row,x1,x2);
    }

    print(c,"Polar NRZ-I");
}

// Manchester
void drawManchester(string bits)
{
    vector<string> c=createCanvas(bits.length());

    int prev=-1;

    for(int i=0;i<bits.length();i++)
    {
        int x1=LEFT_MARGIN+i*BIT_WIDTH;
        int mid=x1+BIT_WIDTH/2;
        int x2=x1+BIT_WIDTH-1;

        int first=(bits[i]=='1')?2:0;
        int second=(bits[i]=='1')?0:2;

        if(i && prev!=first)
            vertical(c,x1,prev,first);

        horizontal(c,first,x1,mid-1);

        vertical(c,mid,first,second);

        horizontal(c,second,mid,x2);

        prev=second;
    }

    print(c,"Manchester");
}

// Differential Manchester
void drawDiffManchester(string bits)
{
    vector<string> c=createCanvas(bits.length());

    int row=0;

    for(int i=0;i<bits.length();i++)
    {
        int x1=LEFT_MARGIN+i*BIT_WIDTH;
        int mid=x1+BIT_WIDTH/2;
        int x2=x1+BIT_WIDTH-1;

        if(bits[i]=='0')
        {
            int newRow=(row==0)?2:0;

            vertical(c,x1,row,newRow);

            row=newRow;
        }

        horizontal(c,row,x1,mid-1);

        int second=(row==0)?2:0;

        vertical(c,mid,row,second);

        horizontal(c,second,mid,x2);

        row=second;
    }

    print(c,"Differential Manchester");
}

int main()
{
    string bits;

    cout<<"Enter Binary String : ";
    cin>>bits;

    if(bits.find_first_not_of("01")!=string::npos)
    {
        cout<<"Invalid Input";
        return 0;
    }

    cout<<"\nInput : "<<bits<<endl;

    drawNRZ(bits,1,"Unipolar NRZ");
    drawNRZ(bits,2,"Polar NRZ-L");
    drawNRZI(bits);
    drawManchester(bits);
    drawDiffManchester(bits);

    return 0;
}