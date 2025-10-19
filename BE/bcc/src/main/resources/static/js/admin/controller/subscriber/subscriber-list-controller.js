(function(){
  'use strict';

  var app = angular.module('BijinApp');
  app.controller('SubscriberController', ['errorHandler', 'subscriberResource', '$scope', '$window', '$modal', '$q', 'subscriberStatus', 'bootstrapModal', 'jobResource',
    function(errorHandler, subscriberResource, $scope, $window,$modal, $q, subscriberStatus, bootstrapModal, jobResource) {

	  var ctrl = this;
      ctrl.page = {
          number : 1
      };

      //ドメイン名取得
      ctrl.domainNameGet = document.domain;

      ctrl.hintForId = {
		place : "部分一致"
      };

      ctrl.searchval = {
    	jobName : null,
    	castName : null
      };

      ctrl.sort = {
        column : null,
        value : null
      };

      ctrl.check = {
    	jobnameSelected : null,
    	castnameSelected : null
      }

      ctrl.messageFlgValue = {
        '0' : "メッセージ無し",// false
        '1' : "メッセージ有り"// true
      }

      // js/client/value/配下のJSから取得
      ctrl.subscriberStatus = subscriberStatus;

      // ページ変換
      // ページ番号は、サーバー(api) 0 開始、クライアント(bootstrap) 1 開始
      ctrl.load = function () {
        subscriberResource.getLightSubscribers({
          number: ctrl.page.number - 1,
          size: ctrl.page.size,
          messageFlg : ctrl.search.messageFlg,
          jobName : ctrl.searchval.jobName,
          castName : ctrl.searchval.castName,
          subscriberStatus : ctrl.search.subscriberStatus,
          sortColumn: ctrl.sort.column,
          order: ctrl.sort.value
        }, function (data) {
          ctrl.page = data;
          ctrl.page.number++;
          var pageValue = [ctrl.page.number, 20];
        }, function (err) {
          errorHandler.handle(err);
        });
      };


      // 判定画面
      ctrl.openDecisionModal = function (subscriber) {
        $modal.open({
          templateUrl: 'subscriber_decision_modal',
          controller: 'SubscriberDecisionController as ctrl',
          size: 'lg',
          resolve: {
            subscriber : function () {
              return {
                subscriber : angular.copy(subscriber),
                noReload : true
              }
            }
          }
        }).result.then(function(){
            ctrl.reload();
        });
      };

        // 応募者詳細
        ctrl.openSubscriberDetailModal = function(subscriberId) {
            subscriberResource.get({id: subscriberId},
                function(data) {
                    $modal.open({
                        templateUrl: 'subscriber_detail_modal',
                        controller: 'SubscriberDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            subscriber : function () {
                                return {
                                    subscriber : angular.copy(data),
                                    noReload : true
                                }
                            }
                        }
                    }).result.then(function(){
                        ctrl.reload();
                    });
                }, function(e) {
                    errorHandler.handle(e);
                }
            );
        };

      // メッセージ詳細画面
      ctrl.subscriberMessageHistory = function(subscriberId) {
          // 現在のページ番号を取得
          if(ctrl.page.number == 0) { ctrl.pageNumber = 1;}
          else if(ctrl.page.number >= 1) { ctrl.pageNumber = ctrl.page.number; }

          subscriberResource.get({id: subscriberId},
              function(data) {
                  var instance = $modal.open({
                      templateUrl: 'message_details_modal',
                      controller: 'MessageDetailsController as ctrl',
                      size: 'lg',
                      resolve: {
                          message : function () {
                              return angular.copy(data);
                          }
                      }
                  });
                  instance.result.then(function(){
                      ctrl.page.number = ctrl.pageNumber;
                      ctrl.load();
                  }, function(){
                      ctrl.page.number = ctrl.pageNumber;
                      ctrl.load();
                  });
              }, function(e) {
                  errorHandler.handle(e);
              }
          );
      }

      // 案件詳細画面
        ctrl.openDetailModal = function(jobId) {
            jobResource.get({id: jobId},
                function(data) {
                    $modal.open({
                        templateUrl: 'job_detail_modal',
                        controller: 'JobDetailController as ctrl',
                        size: 'lg',
                        resolve: {
                            job : function () {
                                return angular.copy(data);
                            }
                        }
                    });
                }, function(error) {
                    errorHandler(error);
                }
            );
        };

      // 応募者CSV出力
      ctrl.outputCsv = function() {
          subscriberResource.outputCsv({id: "all"}, function (data) {
              bootstrapModal.alert('応募者CSV出力処理を受け付けました。').result.then();
          }, function (err) {
              errorHandler.handle(err);
              console.log(err);
          });
      };

      ctrl.reload = function(){
    	  ctrl.load();
      }

      // ソート時設定
      ctrl.sort = function (sortColumn,value) {
    	  ctrl.sort.column = sortColumn;
          ctrl.sort.value = value;
          ctrl.page.number = 1;
          ctrl.load();
      };

      //　検索値設定
      ctrl.setSearchval = function () {
    	  ctrl.searchval.jobName = ctrl.check.jobnameSelected ? ctrl.searchText : null;
    	  ctrl.searchval.castName = ctrl.check.castnameSelected ? ctrl.searchText : null;
      }

      //プルダウン変更時
      ctrl.searchType = function() {
          ctrl.setSearchval();
          ctrl.sort.column = null;
          ctrl.sort.value = null;
          ctrl.page.number = 1;
          ctrl.load();
      }

      // 検索時設定
      ctrl.search = function () {
    	  ctrl.sort.column = null;
          ctrl.sort.value = null;
          ctrl.page.number = 1;
    	  if(!ctrl.check.jobnameSelected && !ctrl.check.castnameSelected) {
    		  ctrl.clear();
    	  } else {
    		  ctrl.setSearchval();
    	  }
          ctrl.load();
      }

      ctrl.pageChange = function(path,profileCode){
    	  　var domain = window.location.hostname;
    	  if(domain == "localhost")domain += ":8080";
    	  ctrl.castBijinProfile = window.location.protocol + "//" + domain + path + profileCode;
    	  $window.open(ctrl.castBijinProfile,"_blank");
      };

      // クリア時設定
      ctrl.clear = function () {
    	  ctrl.search.messageFlg = null;
    	  ctrl.searchval.jobName = null;
    	  ctrl.searchval.castName = null;
    	  ctrl.searchText="";
    	  ctrl.search.subscriberStatus = null;
      };
    }
  ]);
})();