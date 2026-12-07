#include<iostream>
#include<vector>
using namespace std;
void printmidline()
{
    cout<<"";
}
void create_analogsignal(vector<int> Databit){
        int n=Databit.size();
    for(int i=0;i<n;i++)
    {
        if(Databit[i]==0)
        {
            cout<<"---";
        }
        if(Databit[i]==1)
        {
            cout<<"___";
        
        }
        printmidline();
        
    }

}
int main(){
    vector<int> Databit;
    if(!Databit.empty())
    {
        Databit.clear();
    }
    cout<<"Enter No. of bits";
    int n;
    cin>>n;
    for(int i=0;i<n;i++)
    {
        int temp;
        cin>>temp;
        Databit.push_back(temp);
    }
    create_analogsignal(Databit);
    return 0;

}