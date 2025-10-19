(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('SettlementListController',
    ['errorHandler', '$scope', '$modal', '$q', "approvalStatus", 'prefectureValue', 'adminSettlementResource', '$timeout', 'bootstrapModal',
    function(errorHandler, $scope, $modal, $q, approvalStatus, prefectureValue, adminSettlementResource, $timeout, bootstrapModal) {
      var ctrl = this;
      
      ctrl.nowDate = new Date();

      ctrl.cancelType = {
          1: "全て",
          2: "通常の決済",
          3: "キャンセル"
      };

      ctrl.settlementType = {
    	'' : "全て",
    	0: "応募",
    	1: "指名"
      }
      
      ctrl.paymentType = {
    	'' : "全て",
    	1: "カード決済",
    	2: "その他決済",
        3: "請求なし"
      }

      ctrl.accountType = {
    	0: "その他",
    	1: "従量",
    	2: "定額"
      }
      
      ctrl.csvPeriodTyep = {
    		  0:"--",
    		  1:"決済日時",
    		  2:"稼働開始",
    		  3:"稼働終了"
     }

        ctrl.searchval = {
            clientName: null,
            kanaClientName: null,
            jobCode: null,
            castName: null,
            jobName: null,
            profileCode: null
        }

      ctrl.sort = {
        column : null,
        value : null
      }

      ctrl.check = {
          nameSelected: null,
          kanaSelected: null,
          jobIdSelected: null,
          castSelected: null,
          jobNameSelected: null,
          profileCodeSelected: null,
          orderIdSelected: null
      }

      ctrl.setSearchval = function () {
          ctrl.searchval.clientName = ctrl.check.nameSelected ? ctrl.searchText : null;
          ctrl.searchval.kanaClientName = ctrl.check.kanaSelected ? ctrl.searchText : null;
          ctrl.searchval.jobCode = ctrl.check.jobIdSelected ? ctrl.searchText : null;
          ctrl.searchval.castName = ctrl.check.castSelected ? ctrl.searchText : null;
          ctrl.searchval.jobName = ctrl.check.jobNameSelected ? ctrl.searchText : null;
          ctrl.searchval.orderId = ctrl.check.orderIdSelected ? ctrl.searchText : null;
          ctrl.searchval.profileCode = ctrl.check.profileCodeSelected ? ctrl.searchText : null;
      }

      ctrl.search = function() {
        ctrl.setSearchval();
        ctrl.sort.column = null;
        ctrl.sort.value = null;
        ctrl.page.number = 1;
        ctrl.load();
      }

      ctrl.searchType = function() {
        ctrl.setSearchval();
        ctrl.sort.column = null;
        ctrl.sort.value = null;
        ctrl.page.number = 1;
        ctrl.load();
      }
      
      ctrl.setPeriodTargetValue = function(value) {
    	  ctrl.periodTargetValue = value;
      }

      function getDateString(date) {
          if (!date) {
              return null;
          }
          return date.getFullYear()+"/"+("0"+(date.getMonth()+1)).slice(-2)+"/"+("0"+date.getDate()).slice(-2);
      }

      // ページ変換
      // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
        ctrl.load = function () {
            if (ctrl.page.number == 0) ctrl.page.number = 1;
            adminSettlementResource.getPage({
                number: ctrl.page.number - 1,
                size: ctrl.page.size,
                settlementType: ctrl.search.item,
                paymentType: ctrl.search.payment,
                cancelType: ctrl.search.cancel,
                startAmount: ctrl.search.startAmount,
                endAmount: ctrl.search.endAmount,
                startDate: getDateString(ctrl.search.paymentPeriodStart),
                endDate: getDateString(ctrl.search.paymentPeriodEnd),
                clientName: ctrl.searchval.clientName,
                kanaClientName: ctrl.searchval.kanaClientName,
                jobCode: ctrl.searchval.jobCode,
                castName: ctrl.searchval.castName,
                sortColumn: ctrl.sort.column,
                sortOrder: ctrl.sort.value,
                jobName: ctrl.searchval.jobName,
                orderId: ctrl.searchval.orderId,
                profileCode: ctrl.searchval.profileCode
            }, function (data) {
                ctrl.page = data;
                ctrl.page.number++;
            }, function (err) {
                errorHandler.handle(err);
            });
        }

      // ソート時設定
      ctrl.sort = function (sortColumn,value) {
    	ctrl.sort.column = sortColumn;
    	ctrl.sort.value = value;
    	ctrl.page.number = 1;
    	ctrl.load();
      }

      //案件詳細モーダル
      ctrl.openJobDetailModal = function (job) {
          $modal.open({
            templateUrl: 'job_detail_modal',
            controller: 'JobDetailController as ctrl',
            size: 'lg',
            resolve: {
              job : function () {
                return angular.copy({ ...job });
              }
            }
          });
      };

        ctrl.openDetailPage = function(settlementId, jobToken) {
                    var key = settlementId + '-' + jobToken;
                    var encodedKey = window.btoa(encodeURIComponent(escape(key)));
                    window.open('/admin/settlement/detail/' + encodedKey, "_blank");
            }

      // 決済情報詳細モーダル
      ctrl.openSettlementModal = function (settlement, adminRole) {
        $modal.open({
          templateUrl: 'settlement_detail_modal',
          controller: 'SettlementDetailController as ctrl',
          size: 'lg',
          resolve: {
            settlement : function () {
              return {
                settlement: angular.copy(settlement),
                adminRole: adminRole
              }
            }
          }
        }).result.then(function(){
            ctrl.load();
        });
      }
      
      //応募者一覧
      ctrl.openSubscriberModal = function(settlement) {
          $modal.open({
            templateUrl: 'settlement_subscriber_modal',
            controller: 'SettlementSubscriberController as ctrl',
            size: 'lg',
            resolve: {
                settlement : function () {
                    return angular.copy({ ...settlement });
                }
            }
          });
      }

      ctrl.outputCsv = function(periodTargetValue, startLimit, endLimit) {
          adminSettlementResource.outputCsv({periodTargetValue: periodTargetValue ,startLimit : startLimit, endLimit : endLimit}, function (data) {
              bootstrapModal.alert('支払いCSV出力処理を受け付けました。').result.then();
          }, function (err) {
              errorHandler.handle(err);
              console.log(err);
          });
      }

      ctrl.datePicker = function($event, openFlag){
          // カレンダーUIの設定
          $event.preventDefault();
          $event.stopPropagation();
          $timeout(function () {
              ctrl[openFlag] = !ctrl[openFlag];
          });
      }
      
      ctrl.dateUpdate = function(date,type){
      	if(type=="start"){
      		ctrl.startLimit = date.getFullYear()+""+("0"+(date.getMonth()+1)).slice(-2)+""+("0"+date.getDate()).slice(-2);
      	}else{
      		ctrl.endLimit = date.getFullYear()+""+("0"+(date.getMonth()+1)).slice(-2)+""+("0"+date.getDate()).slice(-2);
      	}
      }
      
      ctrl.init = function(){
    	  ctrl.csvPeriodStart = ctrl.nowDate;
    	  ctrl.csvPeriodEnd = ctrl.nowDate;
    	  ctrl.dateUpdate(ctrl.csvPeriodStart,'start');
    	  ctrl.dateUpdate(ctrl.csvPeriodEnd,'end');
      }

      ctrl.checkClientName = function (client) {
          if (client.typeId === 1) {
              if (client.usageCorporateAbbreviation === 0) {
                  return client.companyName;
              }
              if (client.usageCorporateAbbreviation === 1) {
                  return client.corporateAbbreviation + client.companyName;
              }
              if (client.usageCorporateAbbreviation === 2) {
                  return client.companyName + client.corporateAbbreviation;
              }
          }
          return client.companyName;
      }

    }
  ]).config(["datepickerConfig", "datepickerPopupConfig", function(datepickerConfig, datepickerPopupConfig) {
        // カレンダーUIの設定
        angular.extend(datepickerConfig, {
          showWeeks: false,
          formatDay: 'd'
        })

        angular.extend(datepickerPopupConfig, {
          currentText: '今日',
          clearText: 'クリア',
          closeText: '閉じる'
        });
      }]);
})();
