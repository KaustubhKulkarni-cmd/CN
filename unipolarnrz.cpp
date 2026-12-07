#include<iostream>
#include<vector>
using namespace std;
void create_analogsignal(vector<int> Databit)
{   if(Databit[0]==0)
        {
            cout<<"___";
        }
        else if(Databit[0]==1)
        {
            cout<<"---";
        }
    cout<<"|";
    int n=Databit.size();
    for(int i=1;i<n;i++)
    {   
       if(Databit[i]==0)
       {
           cout<<"___";
       }
        if(Databit[i]==1)
       {
           cout<<"---";
       }
       cout<<"|";

    }
    // cout<<"|";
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

