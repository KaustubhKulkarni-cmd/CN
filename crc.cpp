#include<bits/stdc++.h>
using namespace std;

string appendzeroes(string data,int s)
{
data=data+string(s,'0');
return data;
}
string crcdivide(string data,string divisor)
{
    int n=data.length();
    int m=divisor.length();
    for(int i=0;i<=n-m;i++)
    {
        if(data[i]=='1')
        {
            for(int j=0;j<m;j++)
            {
                if(data[i+j]==divisor[j])
                {
                    data[i+j]='0';
                }
                else
                {
                    data[i+j]='1';
                }
            }
        }
    }
    return data.substr(n-m+1,m);
}

int main()
{   
    string orgdata, divisor;
    cout<<"Enter Data : ";
    cin>>orgdata;
    cout<<"Enter Divisor : ";
    cin>>divisor;
    string data=appendzeroes(orgdata,divisor.length()-1);
    cout<<"Data With Appended Zeroes: "<<data<<endl;
    string crc_sender=crcdivide(data,divisor);
    cout<<"CRC With Sender Side : "<<crc_sender<<endl;
    string data_with_crc=orgdata+crc_sender;
    string crc_receiver=crcdivide(data_with_crc,divisor);
    cout<<"CRC With Receiver Side : "<<crc_receiver<<endl;
    if(crc_receiver.find('1')==string::npos)
    {
        cout<<"No Error";
    }
    else
    {
        cout<<"Error";
    }
    return 0;
}
