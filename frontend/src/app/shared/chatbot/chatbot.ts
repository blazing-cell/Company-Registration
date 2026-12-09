
import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { marked } from 'marked';
import { ChatbotService,ChatCompany } from '../../services/chatbot';
import { ConfirmDialog } from '../confirm-dialog/confirm-dialog';
import { CompaniesService } from '../../services/companies';
import { ToastService } from '../../services/toat';

interface ChatMessage {
  role: 'user' | 'assistant';
  text: string;
}

@Component({
  selector: 'app-chatbot',
  standalone: true,
  imports: [CommonModule, FormsModule,ConfirmDialog],
  templateUrl: './chatbot.html',
  styleUrl: './chatbot.scss'
})
export class Chatbot {
  isOpen = false;
  message = '';
  isLoading = false;

  messages: ChatMessage[] = [
    {
      role: 'assistant',
      text: 'Hello! I can help you search CompanyHub companies and answer questions about your data.'
    }
  ];

  deletionCandidates: ChatCompany[] = [];
  selectedCompany: ChatCompany | null = null;

  showSelectionDialog = false;
  showConfirmationDialog = false;

  constructor(private chatbotService: ChatbotService) {}
  private cdr=inject(ChangeDetectorRef);
  private comapnyService=inject(CompaniesService);
  private toastService=inject(ToastService);
  
  toggleChat(): void {
    this.isOpen = !this.isOpen;
  }

formatMessage(text: string): string {
  return marked.parse(text, { async: false }) as string;
}

  

sendMessage(): void {
  const question = this.message.trim();

  if (!question || this.isLoading) {
    return;
  }

  this.messages.push({
    role: 'user',
    text: question
  });

  this.message = '';
  this.isLoading = true;

  this.chatbotService.sendMessage(question)
    .pipe(
      finalize(() => {
        this.isLoading = false;
        this.cdr.detectChanges();
      })
    )
    .subscribe({
      next: (response) => {
        // Display the actual assistant response.
        this.messages.push({
          role: 'assistant',
          text: response.reply
        });


        // Open the company-selection dialog when requested.
        if (
          response.action === 'SELECT_COMPANY_FOR_DELETION' &&
          response.companies?.length
        ) {
          this.deletionCandidates = response.companies;
          this.selectedCompany = null;
          this.showSelectionDialog = true;
          this.showConfirmationDialog = false;
           this.cdr.detectChanges();
        }
         this.cdr.detectChanges();
      },

      error: (error) => {
        console.error('Chatbot request failed:', error);

        this.messages.push({
          role: 'assistant',
          text: 'Unable to contact the AI assistant. Please try again.'
        });
      }
    });
}



  selectCompany(company: ChatCompany): void {
    this.selectedCompany = company;
    this.showSelectionDialog = false;
    this.showConfirmationDialog = true;
    
  }

  cancelSelection(): void {
    this.showSelectionDialog = false;
    this.deletionCandidates = [];
  }

  cancelConfirmation(): void {
    this.showConfirmationDialog = false;
    this.selectedCompany = null;
  }

  
confirmDeletion(): void {
  const company = this.selectedCompany;

  if (!company) {
    return;
  }

  this.comapnyService.deleteCompany(company.id).subscribe({
    next: () => {
      this.messages.push({
        role: 'assistant',
        text: `Company **${company.name}** (ID: ${company.id}) was deleted successfully.`
      });

      this.showConfirmationDialog = false;
      this.selectedCompany = null;
      this.deletionCandidates = [];
   this.toastService.show(`Succesfully delete company ${company.name}`,"success")
      this.cdr.detectChanges();
    },

    error: (error) => {
      console.error('Company deletion failed:', error);
 this.toastService.show(`unsuccessfull in deletting company ${company.name}`,"error")
      this.messages.push({
        role: 'assistant',
        text: `Failed to delete **${company.name}**. Please check your permissions and try again.`
      });

      this.cdr.detectChanges();
    }
  });
}

}
